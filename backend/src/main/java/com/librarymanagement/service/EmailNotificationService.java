package com.librarymanagement.service;
import com.librarymanagement.entity.User; import org.springframework.beans.factory.ObjectProvider; import org.springframework.beans.factory.annotation.Value; import org.springframework.mail.SimpleMailMessage; import org.springframework.mail.javamail.JavaMailSender; import org.springframework.stereotype.Service;
@Service public class EmailNotificationService {
 private final JavaMailSender sender; private final boolean enabled; private final String from;
 public EmailNotificationService(ObjectProvider<JavaMailSender> senders,@Value("${app.email.enabled:false}")boolean enabled,@Value("${MAIL_FROM:library@localhost}")String from){this.sender=senders.getIfAvailable();this.enabled=enabled;this.from=from;}
 public boolean isConfigured(){return enabled&&sender!=null;}
 public boolean send(User user,String subject,String text){if(!isConfigured()||user.getEmail()==null||user.getEmail().isBlank())return false;SimpleMailMessage mail=new SimpleMailMessage();mail.setFrom(from);mail.setTo(user.getEmail());mail.setSubject(subject);mail.setText(text);sender.send(mail);return true;}
}

