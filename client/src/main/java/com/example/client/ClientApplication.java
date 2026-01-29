package com.example.client;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.oauth2.client.OAuth2AuthorizedClientManager;
import org.springframework.security.oauth2.client.annotation.ClientRegistrationId;
import org.springframework.security.oauth2.client.web.client.support.OAuth2RestClientHttpServiceGroupConfigurer;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.service.annotation.GetExchange;
import org.springframework.web.service.registry.ImportHttpServices;

@SpringBootApplication
public class ClientApplication {

    public static void main(String[] args) {
        SpringApplication.run(ClientApplication.class, args);
    }


 /*
    GATEWAY MICRO PROXY
    @Bean
    RouterFunction<ServerResponse> gateway() {
        return route()
                .before(BeforeFilterFunctions.uri("http://localhost:8082/"))
                .filter(TokenRelayFilterFunctions.tokenRelay())
                .before(BeforeFilterFunctions.rewritePath("/api","/"))
                .GET("/api/**", http())

                .build();
    }*/
}



/*
SECURED REST CLIENT
@Configuration
class SecureRestClientConfiguration {

    @Bean
    RestClient http(
            OAuth2AuthorizedClientManager authorizedClientManager,
            RestClient.Builder builder) {
        var requestInterceptor =
                new OAuth2ClientHttpRequestInterceptor(authorizedClientManager);
        return builder
                .requestInterceptor(requestInterceptor)
                .build();
    }
}


@Controller
@ResponseBody
class SecuredRestClientHelloController {

    private final RestClient http;

    SecuredRestClientHelloController(RestClient http) {
        this.http = http;
    }

    @GetMapping("/")
    Message me(@RegisteredOAuth2AuthorizedClient OAuth2AuthorizedClient principal) {
        var at = principal.getAccessToken().getTokenValue();
        return this.http
                .get()
                .uri("http://localhost:8082/message")
                .attributes(clientRegistrationId("spring"))
                .retrieve()
                .body(Message.class);

    }
}
 */
/*
MANUAL HEADER PROPAGATION
@Controller
@ResponseBody
class HelloController {

    private final RestClient http;

    HelloController(RestClient.Builder http) {
        this.http = http.build();
    }

    @GetMapping("/")
    Message me(@RegisteredOAuth2AuthorizedClient OAuth2AuthorizedClient principal) {
        var at = principal.getAccessToken().getTokenValue();
        return this.http
                .get()
                .uri("http://localhost:8082/message")
                .headers(a -> a.setBearerAuth(at)).retrieve()
                .body(Message.class);

    }
}
*/


@ImportHttpServices(MessageClient.class)
@Configuration
class HttpClientConfiguration {

    @Bean
    OAuth2RestClientHttpServiceGroupConfigurer securityConfigurer(
            OAuth2AuthorizedClientManager manager) {
        return OAuth2RestClientHttpServiceGroupConfigurer.from(manager);
    }

}

@Controller
@ResponseBody
class SecuredHttpServiceClientController {

    private final MessageClient mc;

    SecuredHttpServiceClientController(MessageClient mc) {
        this.mc = mc;
    }

    @GetMapping("/httpclient")
    Message message() {
        return this.mc.getMessage();
    }

}

@ClientRegistrationId("spring")
interface MessageClient {

    @GetExchange("http://localhost:8082/message")
    Message getMessage();


}

record Message(String message) {
}