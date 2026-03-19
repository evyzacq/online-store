package com.ecommerce.user.service.impl;

import com.ecommerce.common.constants.ErrorCodes;
import com.ecommerce.common.exception.BusinessException;
import com.ecommerce.user.dto.AddressRequest;
import com.ecommerce.user.dto.AddressResponse;
import com.ecommerce.user.dto.AuthResponse;
import com.ecommerce.user.dto.LoginRequest;
import com.ecommerce.user.dto.RefreshTokenRequest;
import com.ecommerce.user.dto.RegisterRequest;
import com.ecommerce.user.dto.UserProfileUpdateRequest;
import com.ecommerce.user.dto.UserResponse;
import com.ecommerce.user.entity.User;
import com.ecommerce.user.entity.UserAddress;
import com.ecommerce.user.service.UserService;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;

@Service
public class InMemoryUserService implements UserService {

    private static final int ACCESS_TOKEN_EXPIRES_IN = 2 * 60 * 60;

    private final AtomicLong userIdGenerator = new AtomicLong(1000);
    private final AtomicLong addressIdGenerator = new AtomicLong(5000);
    private final ConcurrentMap<Long, User> users = new ConcurrentHashMap<>();
    private final ConcurrentMap<Long, ConcurrentMap<Long, UserAddress>> addresses = new ConcurrentHashMap<>();
    private final ConcurrentMap<String, TokenSession> accessSessions = new ConcurrentHashMap<>();
    private final ConcurrentMap<String, TokenSession> refreshSessions = new ConcurrentHashMap<>();
    private final ConcurrentMap<String, Long> accountIndex = new ConcurrentHashMap<>();

    @Override
    public AuthResponse register(RegisterRequest request) {
        requireText(request.username(), ErrorCodes.INVALID_PARAMETER, "Username is required");
        requireText(request.password(), ErrorCodes.INVALID_PARAMETER, "Password is required");

        if (accountIndex.containsKey(request.username())) {
            throw new BusinessException(ErrorCodes.INVALID_PARAMETER, "Username already exists");
        }

        User user = new User();
        user.setId(userIdGenerator.incrementAndGet());
        user.setUsername(request.username());
        user.setPasswordHash(hash(request.password()));
        user.setPhone(request.phone());
        user.setEmail(request.email());
        user.setNickname(request.username());
        user.setAvatar(defaultAvatar(user.getId()));
        user.setPoints(0);
        user.setLevel(1);
        user.setCreatedAt(LocalDateTime.now());
        user.setUpdatedAt(LocalDateTime.now());

        users.put(user.getId(), user);
        accountIndex.put(user.getUsername(), user.getId());
        if (request.phone() != null && !request.phone().isBlank()) {
            accountIndex.put(request.phone(), user.getId());
        }
        if (request.email() != null && !request.email().isBlank()) {
            accountIndex.put(request.email(), user.getId());
        }

        return createSession(user);
    }

    @Override
    public AuthResponse login(LoginRequest request) {
        Long userId = accountIndex.get(request.account());
        if (userId == null) {
            throw new BusinessException(ErrorCodes.USER_NOT_FOUND, "User not found");
        }

        User user = requireUser(userId);
        if (!Objects.equals(user.getPasswordHash(), hash(request.password()))) {
            throw new BusinessException(ErrorCodes.INVALID_PASSWORD, "Invalid password");
        }
        return createSession(user);
    }

    @Override
    public AuthResponse refresh(RefreshTokenRequest request) {
        TokenSession refreshSession = refreshSessions.get(request.refreshToken());
        if (refreshSession == null) {
            throw new BusinessException(ErrorCodes.TOKEN_INVALID, "Refresh token is invalid");
        }

        User user = requireUser(refreshSession.userId());
        return createSession(user);
    }

    @Override
    public UserResponse getUser(Long userId) {
        return toUserResponse(requireUser(userId));
    }

    @Override
    public UserResponse updateProfile(Long userId, UserProfileUpdateRequest request) {
        User user = requireUser(userId);
        if (request.nickname() != null && !request.nickname().isBlank()) {
            user.setNickname(request.nickname());
        }
        if (request.avatar() != null && !request.avatar().isBlank()) {
            user.setAvatar(request.avatar());
        }
        if (request.email() != null && !request.email().isBlank()) {
            user.setEmail(request.email());
            accountIndex.put(request.email(), userId);
        }
        user.setUpdatedAt(LocalDateTime.now());
        return toUserResponse(user);
    }

    @Override
    public List<AddressResponse> listAddresses(Long userId) {
        requireUser(userId);
        return addresses.getOrDefault(userId, new ConcurrentHashMap<>()).values().stream()
                .sorted(Comparator.comparing(UserAddress::isDefaultAddress).reversed()
                        .thenComparing(UserAddress::getId))
                .map(this::toAddressResponse)
                .collect(Collectors.toList());
    }

    @Override
    public AddressResponse addAddress(Long userId, AddressRequest request) {
        requireUser(userId);
        UserAddress address = buildAddress(userId, null, request);
        addresses.computeIfAbsent(userId, ignored -> new ConcurrentHashMap<>()).put(address.getId(), address);
        if (address.isDefaultAddress()) {
            markDefaultAddress(userId, address.getId());
        }
        return toAddressResponse(address);
    }

    @Override
    public AddressResponse updateAddress(Long userId, Long addressId, AddressRequest request) {
        UserAddress address = requireAddress(userId, addressId);
        address.setReceiverName(request.receiverName());
        address.setPhone(request.phone());
        address.setProvince(request.province());
        address.setCity(request.city());
        address.setDistrict(request.district());
        address.setDetailAddress(request.detailAddress());
        address.setPostalCode(request.postalCode());
        address.setDefaultAddress(Boolean.TRUE.equals(request.isDefault()));
        address.setUpdatedAt(LocalDateTime.now());
        if (address.isDefaultAddress()) {
            markDefaultAddress(userId, addressId);
        }
        return toAddressResponse(address);
    }

    @Override
    public void deleteAddress(Long userId, Long addressId) {
        ConcurrentMap<Long, UserAddress> userAddresses = addresses.get(userId);
        if (userAddresses == null || userAddresses.remove(addressId) == null) {
            throw new BusinessException(ErrorCodes.ADDRESS_NOT_FOUND, "Address not found");
        }
    }

    @Override
    public AddressResponse setDefaultAddress(Long userId, Long addressId) {
        markDefaultAddress(userId, addressId);
        return toAddressResponse(requireAddress(userId, addressId));
    }

    private AuthResponse createSession(User user) {
        String accessToken = "access-" + UUID.randomUUID();
        String refreshToken = "refresh-" + UUID.randomUUID();
        accessSessions.put(accessToken, new TokenSession(user.getId(), "access"));
        refreshSessions.put(refreshToken, new TokenSession(user.getId(), "refresh"));
        return new AuthResponse(
                user.getId(),
                user.getUsername(),
                user.getAvatar(),
                accessToken,
                refreshToken,
                ACCESS_TOKEN_EXPIRES_IN);
    }

    private User requireUser(Long userId) {
        User user = users.get(userId);
        if (user == null) {
            throw new BusinessException(ErrorCodes.USER_NOT_FOUND, "User not found");
        }
        if (!user.isActive()) {
            throw new BusinessException(ErrorCodes.USER_DISABLED, "User is disabled");
        }
        return user;
    }

    private UserAddress requireAddress(Long userId, Long addressId) {
        ConcurrentMap<Long, UserAddress> userAddresses = addresses.get(userId);
        if (userAddresses == null || !userAddresses.containsKey(addressId)) {
            throw new BusinessException(ErrorCodes.ADDRESS_NOT_FOUND, "Address not found");
        }
        return userAddresses.get(addressId);
    }

    private UserAddress buildAddress(Long userId, Long addressId, AddressRequest request) {
        UserAddress address = new UserAddress();
        address.setId(addressId == null ? addressIdGenerator.incrementAndGet() : addressId);
        address.setUserId(userId);
        address.setReceiverName(request.receiverName());
        address.setPhone(request.phone());
        address.setProvince(request.province());
        address.setCity(request.city());
        address.setDistrict(request.district());
        address.setDetailAddress(request.detailAddress());
        address.setPostalCode(request.postalCode());
        address.setDefaultAddress(Boolean.TRUE.equals(request.isDefault()));
        address.setCreatedAt(LocalDateTime.now());
        address.setUpdatedAt(LocalDateTime.now());
        return address;
    }

    private void markDefaultAddress(Long userId, Long addressId) {
        ConcurrentMap<Long, UserAddress> userAddresses = addresses.get(userId);
        if (userAddresses == null || !userAddresses.containsKey(addressId)) {
            throw new BusinessException(ErrorCodes.ADDRESS_NOT_FOUND, "Address not found");
        }
        userAddresses.values().forEach(item -> item.setDefaultAddress(false));
        userAddresses.get(addressId).setDefaultAddress(true);
    }

    private UserResponse toUserResponse(User user) {
        return new UserResponse(
                user.getId(),
                user.getUsername(),
                user.getNickname(),
                user.getAvatar(),
                user.getPhone(),
                user.getEmail(),
                user.getPoints(),
                user.getLevel());
    }

    private AddressResponse toAddressResponse(UserAddress address) {
        return new AddressResponse(
                address.getId(),
                address.getUserId(),
                address.getReceiverName(),
                address.getPhone(),
                address.getProvince(),
                address.getCity(),
                address.getDistrict(),
                address.getDetailAddress(),
                address.getPostalCode(),
                address.isDefaultAddress());
    }

    private String hash(String rawValue) {
        return Integer.toHexString(Objects.requireNonNullElse(rawValue, "").hashCode());
    }

    private void requireText(String value, int code, String message) {
        if (value == null || value.isBlank()) {
            throw new BusinessException(code, message);
        }
    }

    private String defaultAvatar(Long userId) {
        return "https://example.com/avatar/" + userId;
    }

    private record TokenSession(Long userId, String type) {
    }
}
