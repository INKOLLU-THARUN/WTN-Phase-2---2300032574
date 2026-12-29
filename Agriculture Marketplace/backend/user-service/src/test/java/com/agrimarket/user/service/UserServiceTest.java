package com.agrimarket.user.service;

import com.agrimarket.common.enums.UserRole;
import com.agrimarket.common.events.MarketplaceEvents.UserRegisteredEvent;
import com.agrimarket.common.exception.BusinessException;
import com.agrimarket.common.exception.ResourceNotFoundException;
import com.agrimarket.common.security.AuthenticatedUser;
import com.agrimarket.user.dto.UserDtos.AddressRequest;
import com.agrimarket.user.dto.UserDtos.UpdateProfileRequest;
import com.agrimarket.user.entity.UserAddress;
import com.agrimarket.user.entity.UserProfile;
import com.agrimarket.user.repository.UserAddressRepository;
import com.agrimarket.user.repository.UserProfileRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock private UserProfileRepository profileRepository;
    @Mock private UserAddressRepository addressRepository;

    private UserService userService;

    @BeforeEach
    void setUp() {
        userService = new UserService(profileRepository, addressRepository);
    }

    @Test
    void getSupportedLanguages_shouldIncludeAll22ScheduledLanguagesPlusEnglish() {
        var langs = userService.getSupportedLanguages();
        assertEquals(23, langs.size());
    }

    @Test
    void updateLanguage_shouldPersistScheduledIndianLanguage() {
        AuthenticatedUser auth = new AuthenticatedUser(2L, "ramesh@agrimarket.in", "FARMER", "Ramesh");
        UserProfile existing = UserProfile.builder()
                .userId(2L).email("ramesh@agrimarket.in").fullName("Ramesh")
                .phone("9848011223").role(UserRole.FARMER).preferredLanguage("en").build();

        when(profileRepository.findByUserId(2L)).thenReturn(Optional.of(existing));
        when(profileRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        UserProfile updated = userService.updateLanguage(auth, "te");
        assertEquals("te", updated.getPreferredLanguage());
    }

    @Test
    void onUserRegistered_shouldBeIdempotent() {
        when(profileRepository.findByUserId(99L)).thenReturn(Optional.of(new UserProfile()));
        userService.onUserRegistered(UserRegisteredEvent.builder().userId(99L).role("CUSTOMER").build());
        verify(profileRepository, never()).save(any());
    }

    @Test
    void getPreferredLanguage_returnsSavedLanguageOrDefaultsToEnglish() {
        when(profileRepository.findByUserId(2L)).thenReturn(Optional.of(
                UserProfile.builder().userId(2L).preferredLanguage("ta").build()));
        when(profileRepository.findByUserId(404L)).thenReturn(Optional.empty());

        assertEquals("ta", userService.getPreferredLanguage(2L));
        assertEquals("en", userService.getPreferredLanguage(404L));
    }

    @Test
    void updateProfile_preservesExistingFieldsWhenRequestOmitsThem() {
        AuthenticatedUser auth = new AuthenticatedUser(2L, "ramesh@agrimarket.in", "FARMER", "Ramesh");
        UserProfile existing = UserProfile.builder()
                .userId(2L).email("ramesh@agrimarket.in").fullName("Ramesh").phone("9848011223")
                .role(UserRole.FARMER).farmName("Godavari Greens").state("Andhra Pradesh")
                .district("East Godavari").farmAreaAcres(12.5).primaryCrops("Rice").build();

        when(profileRepository.findByUserId(2L)).thenReturn(Optional.of(existing));
        when(profileRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        UserProfile updated = userService.updateProfile(auth, UpdateProfileRequest.builder()
                .fullName("Ramesh Reddy").phone("9848099999").build());

        assertEquals("Ramesh Reddy", updated.getFullName());
        assertEquals("9848099999", updated.getPhone());
        assertEquals("Godavari Greens", updated.getFarmName());
        assertEquals("East Godavari", updated.getDistrict());
        assertEquals(12.5, updated.getFarmAreaAcres());
    }

    @Test
    void addAddress_autoMarksFirstLocationDefaultAndActive() {
        when(addressRepository.findByUserIdOrderByDefaultAddressDescActiveLocationDescIdDesc(2L))
                .thenReturn(List.of());
        when(addressRepository.save(any(UserAddress.class))).thenAnswer(inv -> {
            UserAddress a = inv.getArgument(0);
            a.setId(1L);
            return a;
        });

        UserAddress saved = userService.addAddress(2L, AddressRequest.builder()
                .locationName("Home Farm").addressType("FARM").recipientName("Ramesh")
                .contactPhone("9848011223").streetLine("Plot 1").village("Village A")
                .mandal("Mandal A").city("City A").district("District A")
                .state("Andhra Pradesh").pincode("533001").landArea(5.0).landAreaUnit("ACRE")
                .ownershipType("OWNED").build());

        assertTrue(saved.isDefaultAddress());
        assertTrue(saved.isActiveLocation());
        assertEquals("FARM", saved.getAddressType());
        assertEquals("Village A", saved.getVillage());
    }

    @Test
    void setDefaultAndActive_enforcesSingleFlagAndOwnership() {
        UserAddress loc1 = UserAddress.builder().id(1L).userId(2L).addressType("FARM").defaultAddress(true).activeLocation(true).build();
        UserAddress loc2 = UserAddress.builder().id(2L).userId(2L).addressType("FARM").defaultAddress(false).activeLocation(false).build();
        when(addressRepository.findByIdAndUserId(2L, 2L)).thenReturn(Optional.of(loc2));
        when(addressRepository.findByIdAndUserId(2L, 99L)).thenReturn(Optional.empty());
        when(addressRepository.findByUserIdOrderByDefaultAddressDescActiveLocationDescIdDesc(2L))
                .thenReturn(new ArrayList<>(List.of(loc1, loc2)));

        userService.setDefaultAddress(2L, 2L);
        assertFalse(loc1.isDefaultAddress());
        assertTrue(loc2.isDefaultAddress());

        userService.setActiveLocation(2L, 2L);
        assertFalse(loc1.isActiveLocation());
        assertTrue(loc2.isActiveLocation());

        assertThrows(ResourceNotFoundException.class, () -> userService.setDefaultAddress(99L, 2L));
    }

    @Test
    void getPublicPickupAddresses_filtersOutResidentialAndDelivery() {
        UserAddress farm = UserAddress.builder().id(1L).userId(2L).addressType("FARM").build();
        UserAddress home = UserAddress.builder().id(2L).userId(2L).addressType("RESIDENTIAL").build();
        UserAddress delivery = UserAddress.builder().id(3L).userId(2L).addressType("DELIVERY").build();
        UserAddress warehouse = UserAddress.builder().id(4L).userId(2L).addressType("WAREHOUSE").build();
        when(addressRepository.findByUserIdOrderByDefaultAddressDescActiveLocationDescIdDesc(2L))
                .thenReturn(List.of(farm, home, delivery, warehouse));

        List<UserAddress> result = userService.getPublicPickupAddresses(2L);
        assertEquals(2, result.size());
        assertTrue(result.stream().allMatch(a -> List.of("FARM", "WAREHOUSE").contains(a.getAddressType())));
    }

    @Test
    void loadAvatar_rejectsPathTraversal() {
        for (String bad : new String[]{"../secret.txt", "a/b.png", "..\\win.ini", "x\0.png", " ", null}) {
            BusinessException ex = assertThrows(BusinessException.class, () -> userService.loadAvatar(bad));
            assertEquals("INVALID_FILENAME", ex.getErrorCode());
        }
    }
}
