import { render, screen, waitFor } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { MemoryRouter } from 'react-router-dom'
import { beforeEach, describe, expect, it, vi } from 'vitest'
import App from './App'
import { api } from './api'

vi.mock('./api', () => ({
  api: { get: vi.fn(), post: vi.fn(), put: vi.fn(), delete: vi.fn() },
}))

const mockedApi = vi.mocked(api)

function renderApp(path = '/') {
  return render(<MemoryRouter initialEntries={[path]}><App /></MemoryRouter>)
}

function signInAsMember() {
  sessionStorage.setItem('library-user', JSON.stringify({
    id: 1, name: 'Test Member', email: 'member@example.test', role: 'MEMBER', accountStatus: 'ACTIVE',
  }))
  sessionStorage.setItem('library-token', 'test-member-token')
}

describe('authentication and role navigation', () => {
  beforeEach(() => {
    sessionStorage.clear()
    mockedApi.get.mockImplementation((url) => Promise.resolve({
      data: String(url).includes('/books') ? { content: [] }
        : String(url).includes('/notifications') ? { items: [] } : [],
    } as never))
    mockedApi.post.mockReset()
  })

  it('sends signed-out users to the login form and enforces required fields', async () => {
    renderApp()
    expect(await screen.findByRole('heading', { name: 'Your library, in one place.' })).toBeInTheDocument()
    const submit = screen.getByRole('button', { name: /sign in/i })
    await userEvent.click(submit)
    expect(mockedApi.post).not.toHaveBeenCalled()
  })

  it('shows login errors and allows a member login', async () => {
    mockedApi.post.mockRejectedValueOnce({ response: { data: { message: 'Invalid credentials' } } })
    renderApp('/login')
    await userEvent.type(screen.getByLabelText('Email address'), 'member@example.test')
    await userEvent.type(screen.getByLabelText('Password'), 'invalid-password')
    await userEvent.click(screen.getByRole('button', { name: /sign in/i }))
    expect(await screen.findByText('Invalid credentials')).toBeInTheDocument()

    mockedApi.post.mockResolvedValueOnce({ data: {
      user: { id: 1, name: 'Test Member', email: 'member@example.test', role: 'MEMBER', accountStatus: 'ACTIVE' },
      token: 'test-member-token',
    } } as never)
    await userEvent.click(screen.getByRole('button', { name: /sign in/i }))
    expect(await screen.findByRole('link', { name: 'Explore books' })).toBeInTheDocument()
    expect(screen.queryByRole('link', { name: 'Members' })).not.toBeInTheDocument()
    await waitFor(() => expect(sessionStorage.getItem('library-token')).toBe('test-member-token'))
  })

  it('shows librarian-only navigation after librarian login', async () => {
    mockedApi.post.mockResolvedValueOnce({ data: {
      user: { id: 2, name: 'Test Librarian', email: 'librarian@example.test', role: 'LIBRARIAN', accountStatus: 'ACTIVE' },
      token: 'test-librarian-token',
    } } as never)
    renderApp('/login')
    await userEvent.type(screen.getByLabelText('Email address'), 'librarian@example.test')
    await userEvent.type(screen.getByLabelText('Password'), 'valid-test-password')
    await userEvent.click(screen.getByRole('button', { name: /sign in/i }))
    expect(await screen.findByRole('link', { name: 'Members' })).toBeInTheDocument()
    expect(screen.getByRole('link', { name: 'Audit log' })).toBeInTheDocument()
    expect(screen.queryByRole('link', { name: 'Preferences' })).not.toBeInTheDocument()
  })

  it('searches the catalog and borrows an available book', async () => {
    signInAsMember()
    mockedApi.get.mockResolvedValue({ data: {
      content: [{ id: 7, title: 'The Pragmatic Programmer', author: 'Andy Hunt', genre: 'Computer Science', availableCopies: 1 }],
      totalPages: 1,
    } } as never)
    mockedApi.post.mockResolvedValue({ data: { dueDate: '2026-12-16' } } as never)

    renderApp('/books')
    expect(await screen.findByRole('heading', { name: 'The Pragmatic Programmer' })).toBeInTheDocument()
    const search = screen.getByPlaceholderText('Search by title, author, or ISBN')
    await userEvent.type(search, 'pragmatic')
    await waitFor(() => expect(mockedApi.get).toHaveBeenCalledWith('/books', expect.objectContaining({
      params: expect.objectContaining({ search: 'pragmatic' }),
    })))

    await userEvent.click(screen.getByRole('button', { name: 'Borrow' }))
    expect(await screen.findByText('Book borrowed successfully. Due 2026-12-16.')).toBeInTheDocument()
    expect(mockedApi.post).toHaveBeenCalledWith('/transactions/borrow', { bookId: 7 })
  })

  it('returns a book from the member loan list', async () => {
    signInAsMember()
    mockedApi.get.mockImplementation((url) => Promise.resolve({
      data: String(url) === '/transactions/my' ? [{
        id: 12,
        book: { id: 7, title: 'The Pragmatic Programmer', author: 'Andy Hunt' },
        borrowDate: '2026-12-01', dueDate: '2026-12-16', status: 'BORROWED',
      }] : [],
    } as never))
    mockedApi.put.mockResolvedValue({ data: {} } as never)

    renderApp('/transactions')
    expect(await screen.findByText('The Pragmatic Programmer')).toBeInTheDocument()
    await userEvent.click(screen.getByRole('button', { name: 'Return' }))

    expect(await screen.findByText('Book returned successfully.')).toBeInTheDocument()
    expect(mockedApi.put).toHaveBeenCalledWith('/transactions/12/return')
  })
})
