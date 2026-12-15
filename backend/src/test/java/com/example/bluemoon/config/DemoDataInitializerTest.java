package com.example.bluemoon.config;

import com.example.bluemoon.model.AppUser;
import com.example.bluemoon.model.Household;
import com.example.bluemoon.model.Resident;
import com.example.bluemoon.repository.*;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.security.crypto.password.PasswordEncoder;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class DemoDataInitializerTest {
    private final AppUserRepository users = mock(AppUserRepository.class);
    private final AppRoleRepository roles = mock(AppRoleRepository.class);
    private final ApartmentRepository apartments = mock(ApartmentRepository.class);
    private final HouseholdRepository households = mock(HouseholdRepository.class);
    private final ResidentRepository residents = mock(ResidentRepository.class);
    private final PasswordEncoder encoder = mock(PasswordEncoder.class);

    private DemoDataInitializer initializer(String password) {
        return new DemoDataInitializer(users, roles, apartments, households, residents, encoder, password);
    }

    @Test void createsFourActiveRolesAndLinksResidentWithoutStoringPlaintext() {
        when(apartments.save(any())).thenAnswer(i -> i.getArgument(0));
        when(households.save(any())).thenAnswer(i -> i.getArgument(0));
        when(residents.save(any())).thenAnswer(i -> {
            Resident r = i.getArgument(0); r.setId(42L); return r;
        });
        when(roles.findByCode(anyString())).thenReturn(Optional.empty());
        when(roles.save(any())).thenAnswer(i -> i.getArgument(0));
        when(encoder.encode("demo-password-123")).thenReturn("encoded-password");
        initializer("demo-password-123").run(null);
        ArgumentCaptor<AppUser> captured = ArgumentCaptor.forClass(AppUser.class);
        verify(users, times(4)).save(captured.capture());
        assertEquals(4, captured.getAllValues().stream().map(AppUser::getUsername).distinct().count());
        for (AppUser user : captured.getAllValues()) {
            assertTrue(user.isActive());
            assertEquals("encoded-password", user.getPasswordHash());
            assertEquals(1, user.getRoles().size());
            if (user.getUsername().equals("cudan01")) assertEquals(42L, user.getResidentId());
            else assertNull(user.getResidentId());
        }
        when(users.count()).thenReturn(4L);
        initializer("demo-password-123").run(null);
        verify(users, times(4)).save(any());
    }

    @Test void doesNotModifyExistingBusinessData() {
        when(households.count()).thenReturn(1L);
        initializer("demo-password-123").run(null);
        verify(users, never()).save(any());
        verify(households, never()).save(any(Household.class));
        verifyNoInteractions(encoder, roles, residents);
    }

    @Test void refusesMissingPasswordBeforeWritingAnything() {
        assertThrows(IllegalStateException.class, () -> initializer("").run(null));
        verify(users, never()).save(any());
        verify(households, never()).save(any());
        verify(residents, never()).save(any());
    }
}
