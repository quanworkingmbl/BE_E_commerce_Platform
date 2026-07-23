package com.ecommerce.module.user.controller;

import com.ecommerce.common.dto.ApiResponse;
import com.ecommerce.module.user.dto.AddressRequest;
import com.ecommerce.module.user.dto.AddressResponse;
import com.ecommerce.module.user.service.AddressService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/users/me/addresses")
@RequiredArgsConstructor
@Tag(name = "User Addresses")
public class AddressController {

    private final AddressService addressService;

    @GetMapping
    @Operation(summary = "List my addresses")
    public ApiResponse<List<AddressResponse>> list() {
        return ApiResponse.ok(addressService.list());
    }

    @GetMapping("/{id}")
    public ApiResponse<AddressResponse> get(@PathVariable Long id) {
        return ApiResponse.ok(addressService.getById(id));
    }

    @PostMapping
    public ApiResponse<AddressResponse> create(@Valid @RequestBody AddressRequest request) {
        return ApiResponse.ok(addressService.create(request), "Address created");
    }

    @PutMapping("/{id}")
    public ApiResponse<AddressResponse> update(@PathVariable Long id, @Valid @RequestBody AddressRequest request) {
        return ApiResponse.ok(addressService.update(id, request), "Address updated");
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Void> delete(@PathVariable Long id) {
        addressService.delete(id);
        return ApiResponse.ok(null, "Address deleted");
    }

    @PatchMapping("/{id}/default")
    public ApiResponse<AddressResponse> setDefault(@PathVariable Long id) {
        return ApiResponse.ok(addressService.setDefault(id), "Default address updated");
    }
}
