package com.example.demo.service;

import org.springframework.stereotype.Service;

import com.example.demo.dto.messages.MessageRequest;
import com.example.demo.entity.Message;
import com.example.demo.entity.Rental;
import com.example.demo.entity.User;
import com.example.demo.exception.RentalNotFoundException;
import com.example.demo.exception.UserNotFoundException;
import com.example.demo.repository.MessageRepository;
import com.example.demo.repository.RentalRepository;
import com.example.demo.repository.UserRepository;

@Service 
public class MessageService {

    private final MessageRepository messageRepository;
    private final UserRepository userRepository;
    private final RentalRepository rentalRepository;

    public MessageService(MessageRepository messageRepository, UserRepository userRepository, RentalRepository rentalRepository) {
        this.messageRepository = messageRepository;
        this.userRepository = userRepository;
        this.rentalRepository = rentalRepository;
}
    public void createMessage(MessageRequest request, String userEmail) {
        User user = userRepository.findByEmail(userEmail).orElseThrow(UserNotFoundException::new );

        Rental rental = rentalRepository.findById(request.rentalId()).orElseThrow(RentalNotFoundException::new); 

         Message message = new Message();
         message.setRental(rental);
         message.setUser(user);
         message.setMessage(request.message());

         messageRepository.save(message);
         
    }
}