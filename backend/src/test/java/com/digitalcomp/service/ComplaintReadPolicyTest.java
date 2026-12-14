package com.digitalcomp.service;

import com.digitalcomp.entity.Complaint;
import com.digitalcomp.entity.User;
import com.digitalcomp.enums.Role;
import com.digitalcomp.exception.ResourceNotFoundException;
import com.digitalcomp.repository.ComplaintHistoryRepository;
import com.digitalcomp.repository.ComplaintRepository;
import com.digitalcomp.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ComplaintReadPolicyTest {
    @Mock UserRepository users;
    @Mock ComplaintRepository complaints;
    @Mock ComplaintHistoryRepository history;
    @InjectMocks ComplaintService service;

    @Test
    void userReadsTheirOwnComplaintAndHistory() {
        User owner = User.builder().id(2L).email("owner@example.net").role(Role.USER).build();
        when(users.findByEmail(owner.getEmail())).thenReturn(Optional.of(owner));
        when(complaints.findByIdAndRaisedById(1L, 2L))
                .thenReturn(Optional.of(Complaint.builder().id(1L).raisedBy(owner).build()));
        assertNotNull(service.getComplaintById(1L, owner.getEmail()));
        assertTrue(service.getComplaintHistory(1L, owner.getEmail()).isEmpty());
        verify(history).findByComplaintIdOrderByChangedAtDesc(1L);
        verify(complaints, never()).findById(anyLong());
    }

    @Test
    void nonOwnerGetsNoComplaintOrHistory() {
        User user = User.builder().id(3L).email("user@example.net").role(Role.USER).build();
        when(users.findByEmail(user.getEmail())).thenReturn(Optional.of(user));
        assertThrows(ResourceNotFoundException.class,
                () -> service.getComplaintById(1L, user.getEmail()));
        assertThrows(ResourceNotFoundException.class,
                () -> service.getComplaintHistory(1L, user.getEmail()));
        verify(complaints, never()).findById(anyLong());
        verifyNoInteractions(history);
    }

    @Test
    void adminCanReadComplaintHistory() {
        User admin = User.builder().email("admin@example.net").role(Role.ADMIN).build();
        when(users.findByEmail(admin.getEmail())).thenReturn(Optional.of(admin));
        when(complaints.findById(1L)).thenReturn(Optional.of(Complaint.builder().id(1L).build()));
        assertTrue(service.getComplaintHistory(1L, admin.getEmail()).isEmpty());
        verify(history).findByComplaintIdOrderByChangedAtDesc(1L);
    }
}
