package com.ecommerce.user.controller;

import com.ecommerce.common.constants.ErrorCodes;
import com.ecommerce.common.constants.HeaderNames;
import com.ecommerce.common.exception.BusinessException;
import com.ecommerce.common.response.ApiResponse;
import com.ecommerce.user.dto.AddressRequest;
import com.ecommerce.user.dto.AddressResponse;
import com.ecommerce.user.service.UserService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/addresses")
public class AddressController {

    private final UserService userService;

    public AddressController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping
    public ApiResponse<List<AddressResponse>> list(@RequestHeader(value = HeaderNames.USER_ID, required = false) Long userId) {
        return ApiResponse.success(userService.listAddresses(requireUserId(userId)));
    }

    @PostMapping
    public ApiResponse<AddressResponse> create(
            @RequestHeader(value = HeaderNames.USER_ID, required = false) Long userId,
            @Valid @RequestBody AddressRequest request) {
        return ApiResponse.success(userService.addAddress(requireUserId(userId), request));
    }

    @PutMapping("/{id}")
    public ApiResponse<AddressResponse> update(
            @RequestHeader(value = HeaderNames.USER_ID, required = false) Long userId,
            @PathVariable Long id,
            @Valid @RequestBody AddressRequest request) {
        return ApiResponse.success(userService.updateAddress(requireUserId(userId), id, request));
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Void> delete(
            @RequestHeader(value = HeaderNames.USER_ID, required = false) Long userId,
            @PathVariable Long id) {
        userService.deleteAddress(requireUserId(userId), id);
        return ApiResponse.success("Deleted", (Void) null);
    }

    @PutMapping("/{id}/default")
    public ApiResponse<AddressResponse> setDefault(
            @RequestHeader(value = HeaderNames.USER_ID, required = false) Long userId,
            @PathVariable Long id) {
        return ApiResponse.success(userService.setDefaultAddress(requireUserId(userId), id));
    }

    private Long requireUserId(Long userId) {
        if (userId == null) {
            throw new BusinessException(ErrorCodes.MISSING_PARAMETER, "Missing X-User-Id header");
        }
        return userId;
    }
}
