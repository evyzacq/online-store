package com.ecommerce.user.service.impl;

import com.ecommerce.user.dto.AddressRequest;
import com.ecommerce.user.dto.LoginRequest;
import com.ecommerce.user.dto.RegisterRequest;
import org.junit.jupiter.api.Test;
import static org.assertj.core.api.Assertions.assertThat;

class InMemoryUserServiceTest {

    @Test
    void registerLoginAndManageAddresses() {
        InMemoryUserService service = new InMemoryUserService();

        var auth = service.register(new RegisterRequest("luna", "secret123", "13800000000", "luna@example.com"));
        var login = service.login(new LoginRequest("luna", "secret123"));

        assertThat(auth.userId()).isEqualTo(login.userId());
        assertThat(auth.accessToken()).isNotBlank();

        var address1 = service.addAddress(auth.userId(), new AddressRequest(
                "Luna",
                "13800000000",
                "Shanghai",
                "Shanghai",
                "Jingan",
                "West Nanjing Road 128",
                "200040",
                true));
        var address2 = service.addAddress(auth.userId(), new AddressRequest(
                "Luna",
                "13800000001",
                "Zhejiang",
                "Hangzhou",
                "Xihu",
                "Lingyin Road 18",
                "310000",
                false));

        assertThat(service.listAddresses(auth.userId()))
                .hasSize(2)
                .extracting("isDefault")
                .containsExactly(true, false);

        service.setDefaultAddress(auth.userId(), address2.id());

        assertThat(service.listAddresses(auth.userId()))
                .extracting("id")
                .containsExactly(address2.id(), address1.id());
        assertThat(service.getUser(auth.userId()).username()).isEqualTo("luna");
    }
}
