package com.ridelink.driver_service.service;

import com.ridelink.driver_service.dto.DriverRegistrationRequest;
import com.ridelink.driver_service.dto.DriverResponse;
import com.ridelink.driver_service.dto.VehicleDto;
import com.ridelink.driver_service.exception.BadRequestException;
import com.ridelink.driver_service.model.DriverProfile;
import com.ridelink.driver_service.model.DriverStatus;
import com.ridelink.driver_service.model.Vehicle;
import com.ridelink.driver_service.model.VehicleType;
import com.ridelink.driver_service.repository.DriverProfileRepository;
import com.ridelink.driver_service.repository.VehicleRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class DriverServiceTest {

    @Mock
    private DriverProfileRepository driverRepository;

    @Mock
    private VehicleRepository vehicleRepository;

    @InjectMocks
    private DriverService driverService;

    private DriverProfile sampleProfile;
    private Vehicle sampleVehicle;

    @BeforeEach
    void setUp() {
        sampleVehicle = new Vehicle();
        sampleVehicle.setId(10L);
        sampleVehicle.setMake("Toyota");
        sampleVehicle.setModel("Prius");
        sampleVehicle.setLicensePlate("WP-CAD-1234");
        sampleVehicle.setColor("White");
        sampleVehicle.setVehicleType(VehicleType.SEDAN);
        sampleVehicle.setCapacity(4);

        sampleProfile = new DriverProfile();
        sampleProfile.setId(1L);
        sampleProfile.setAccountId(100L);
        sampleProfile.setFullName("Kamal Perera");
        sampleProfile.setLicenseNumber("B1234567");
        sampleProfile.setPhoneNumber("+94712345678");
        sampleProfile.setStatus(DriverStatus.AVAILABLE);
        sampleProfile.setServiceCity("Colombo");
        sampleProfile.setCurrentLatitude(6.9271);
        sampleProfile.setCurrentLongitude(79.8612);
        sampleProfile.setVehicle(sampleVehicle);
    }

    @Test
    void testRegisterDriver_Success() {
        DriverRegistrationRequest request = new DriverRegistrationRequest();
        request.setAccountId(100L);
        request.setFullName("Kamal Perera");
        request.setLicenseNumber("B1234567");
        request.setPhoneNumber("+94712345678");
        request.setServiceCity("Colombo");
        request.setVehicle(new VehicleDto("Toyota", "Prius", "WP-CAD-1234", "White", VehicleType.SEDAN, 4));

        when(driverRepository.existsByAccountId(100L)).thenReturn(false);
        when(driverRepository.existsByLicenseNumber("B1234567")).thenReturn(false);
        when(vehicleRepository.existsByLicensePlate("WP-CAD-1234")).thenReturn(false);
        when(driverRepository.save(any(DriverProfile.class))).thenReturn(sampleProfile);

        DriverResponse response = driverService.registerDriver(request);

        assertNotNull(response);
        assertEquals("Kamal Perera", response.getFullName());
        assertEquals(DriverStatus.AVAILABLE, response.getStatus());
        verify(driverRepository, times(1)).save(any(DriverProfile.class));
    }

    @Test
    void testRegisterDriver_DuplicateAccount_ThrowsBadRequest() {
        DriverRegistrationRequest request = new DriverRegistrationRequest();
        request.setAccountId(100L);

        when(driverRepository.existsByAccountId(100L)).thenReturn(true);

        assertThrows(BadRequestException.class, () -> driverService.registerDriver(request));
        verify(driverRepository, never()).save(any(DriverProfile.class));
    }

    @Test
    void testAssignDriver_Success() {
        when(driverRepository.findById(1L)).thenReturn(Optional.of(sampleProfile));
        when(driverRepository.save(any(DriverProfile.class))).thenReturn(sampleProfile);

        DriverResponse response = driverService.assignDriver(1L);

        assertNotNull(response);
        assertEquals(DriverStatus.BUSY, sampleProfile.getStatus());
        verify(driverRepository).save(sampleProfile);
    }

    @Test
    void testAssignDriver_WhenAlreadyBusy_ThrowsBadRequest() {
        sampleProfile.setStatus(DriverStatus.BUSY);
        when(driverRepository.findById(1L)).thenReturn(Optional.of(sampleProfile));

        assertThrows(BadRequestException.class, () -> driverService.assignDriver(1L));
        verify(driverRepository, never()).save(sampleProfile);
    }

    @Test
    void testReleaseDriver_Success() {
        sampleProfile.setStatus(DriverStatus.BUSY);
        when(driverRepository.findById(1L)).thenReturn(Optional.of(sampleProfile));
        when(driverRepository.save(any(DriverProfile.class))).thenReturn(sampleProfile);

        DriverResponse response = driverService.releaseDriver(1L);

        assertNotNull(response);
        assertEquals(DriverStatus.AVAILABLE, sampleProfile.getStatus());
    }

    @Test
    void testGetAvailableDrivers_Success() {
        when(driverRepository.findByStatusAndServiceCityIgnoreCase(DriverStatus.AVAILABLE, "Colombo"))
                .thenReturn(Collections.singletonList(sampleProfile));

        List<DriverResponse> available = driverService.getAvailableDrivers("Colombo");

        assertNotNull(available);
        assertEquals(1, available.size());
    }
}
