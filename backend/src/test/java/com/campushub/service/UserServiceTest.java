package com.campushub.service;

import com.campushub.entity.User;
import com.campushub.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private UserService userService;

    @Test
    void register_success() {
        when(userRepository.existsByAccount("alice")).thenReturn(false);
        when(userRepository.save(any())).thenAnswer(invocation -> {
            User u = invocation.getArgument(0);
            u.setId(1L);
            return u;
        });

        User created = userService.register("alice", "password123", "Alice", "CS", "12345");
        assertNotNull(created);
        assertEquals(1L, created.getId());
        assertEquals("alice", created.getAccount());
        assertNotEquals("password123", created.getPassword()); // should be encoded
        verify(userRepository).save(any());
    }

    @Test
    void login_success() {
        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
        User u = new User();
        u.setId(2L);
        u.setAccount("bob");
        u.setPassword(encoder.encode("secret"));
        u.setStatus("active");

        when(userRepository.findByAccount("bob")).thenReturn(Optional.of(u));

        User result = userService.login("bob", "secret");
        assertNotNull(result);
        assertEquals(2L, result.getId());
    }

    @Test
    void login_wrongPassword_throws() {
        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
        User u = new User();
        u.setId(3L);
        u.setAccount("charlie");
        u.setPassword(encoder.encode("rightpass"));
        u.setStatus("active");

        when(userRepository.findByAccount("charlie")).thenReturn(Optional.of(u));

        RuntimeException ex = assertThrows(RuntimeException.class, () -> userService.login("charlie", "wrong"));
        assertTrue(ex.getMessage().contains("密码错误"));
    }

    @Test
    void getUserById_notFound_throws() {
        when(userRepository.findById(999L)).thenReturn(Optional.empty());
        RuntimeException ex = assertThrows(RuntimeException.class, () -> userService.getUserById(999L));
        assertTrue(ex.getMessage().contains("用户不存在"));
    }

    @Test
    void updateProfile_success() {
        User u = new User();
        u.setId(4L);
        u.setNickname("Old");
        u.setCollege("OldCollege");

        when(userRepository.findById(4L)).thenReturn(Optional.of(u));
        when(userRepository.save(any())).thenAnswer(invocation -> invocation.getArgument(0));

        User updated = userService.updateProfile(4L, "NewNick", "avatar.png", "NewCollege", "999");
        assertEquals("NewNick", updated.getNickname());
        assertEquals("NewCollege", updated.getCollege());
        assertEquals("999", updated.getPhone());
        verify(userRepository).save(any());
    }
}
