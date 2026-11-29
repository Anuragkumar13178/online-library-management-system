package com.librarymanagement.dto;
import jakarta.validation.constraints.*;
public class ApiDtos {
 public record Register(@NotBlank @Size(max=120) String name,@NotBlank @Email @Size(max=190) String email,@NotBlank @Size(min=8,max=100) String password,@Size(max=40) String phone){}
 public record Login(@NotBlank @Email @Size(max=190) String email,@NotBlank @Size(max=100) String password){}
 public record BookInput(@NotBlank @Size(max=255) String title,@NotBlank @Size(max=255) String author,@NotBlank @Size(max=40) String isbn,@Size(max=120) String genre,@Size(max=255) String publisher,@Min(0) Integer publicationYear,@Min(0) Integer quantity,@Size(max=1000) String coverImage,@Size(max=10000) String description){}
 public record ProfileInput(@NotBlank @Size(max=120) String name,@NotBlank @Email @Size(max=190) String email,@Size(max=40) String phone){}
 public record PasswordInput(@NotBlank String currentPassword,@NotBlank @Size(min=8) String newPassword){}
 public record BorrowInput(@NotNull Long bookId){}
 public record FinePayment(@NotNull @DecimalMin(value="0.01") java.math.BigDecimal amount){}
}

