package com.example.demo.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.mockito.ArgumentMatchers.any;

import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import com.example.demo.dto.messages.MessageRequest;
import com.example.demo.entity.Message;
import com.example.demo.entity.Rental;
import com.example.demo.entity.User;
import com.example.demo.exception.RentalNotFoundException;
import com.example.demo.exception.UserNotFoundException;
import com.example.demo.repository.MessageRepository;
import com.example.demo.repository.RentalRepository;
import com.example.demo.repository.UserRepository;

class MessageServiceTest {

    private static final Integer RENTAL_ID = 12;
    private static final String USER_EMAIL = "sender@test.com";

    private final MessageRepository messageRepository = mock(MessageRepository.class);
    private final UserRepository userRepository = mock(UserRepository.class);
    private final RentalRepository rentalRepository = mock(RentalRepository.class);
    private final MessageService messageService =
            new MessageService(messageRepository, userRepository, rentalRepository);

    @Test
    void createMessageSavesMessageWithAuthenticatedUserAndRental() {
        User sender = new User();
        sender.setId(4);
        sender.setEmail(USER_EMAIL);
        Rental rental = new Rental();
        rental.setId(RENTAL_ID);
        MessageRequest request = new MessageRequest(RENTAL_ID, "Is the property available?");
        when(userRepository.findByEmail(USER_EMAIL)).thenReturn(Optional.of(sender));
        when(rentalRepository.findById(RENTAL_ID)).thenReturn(Optional.of(rental));

        messageService.createMessage(request, USER_EMAIL);

        ArgumentCaptor<Message> messageCaptor = ArgumentCaptor.forClass(Message.class);
        verify(messageRepository).save(messageCaptor.capture());
        Message savedMessage = messageCaptor.getValue();

        assertEquals(rental, savedMessage.getRental());
        assertEquals(sender, savedMessage.getUser());
        assertEquals("Is the property available?", savedMessage.getMessage());
    }

    @Test
    void createMessageRejectsUnknownUserBeforeLookingUpRental() {
        MessageRequest request = new MessageRequest(RENTAL_ID, "Is the property available?");
        when(userRepository.findByEmail(USER_EMAIL)).thenReturn(Optional.empty());

        assertThrows(
                UserNotFoundException.class,
                () -> messageService.createMessage(request, USER_EMAIL));

        verifyNoInteractions(rentalRepository, messageRepository);
    }

    @Test
    void createMessageDoesNotSaveWhenRentalDoesNotExist() {
        User sender = new User();
        sender.setEmail(USER_EMAIL);
        MessageRequest request = new MessageRequest(RENTAL_ID, "Is the property available?");
        when(userRepository.findByEmail(USER_EMAIL)).thenReturn(Optional.of(sender));
        when(rentalRepository.findById(RENTAL_ID)).thenReturn(Optional.empty());

        assertThrows(
                RentalNotFoundException.class,
                () -> messageService.createMessage(request, USER_EMAIL));

        verify(messageRepository, never()).save(any(Message.class));
    }
}
