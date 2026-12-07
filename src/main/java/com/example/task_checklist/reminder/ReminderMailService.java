package com.example.task_checklist.reminder;

import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class ReminderMailService {

	private final JavaMailSender mailSender;

	public ReminderMailService(JavaMailSender mailSender) {
		this.mailSender = mailSender;
	}

	public void sendReminder(String to, String subject, String body) {

		SimpleMailMessage message = new SimpleMailMessage();

		message.setTo(to);
		message.setSubject(subject);
		message.setText(body);
		message.setFrom("reminder@myapp.com");

		mailSender.send(message);
	}
}