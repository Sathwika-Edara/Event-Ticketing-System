package com.event.ticketing.event_ticketing_system.config;



import com.stripe.Stripe;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;


@Configuration
public class StripeConfig {

    // Injects the value of 'stripe.api.secret-key' from application.properties
    // into this field. The @Value annotation is Spring's way of reading
    // externalized configuration.
    @Value("${stripe.api.secret-key}")
    private String secretKey;

    /**
     * This method is annotated with @PostConstruct, which means it will be
     * executed by the Spring container after the bean has been constructed and
     * its dependencies (like the 'secretKey' field) have been injected.
     * It's the perfect place for one-time initializations.
     */
    @PostConstruct
    public void initStripe() {
        // Sets the global API key for the Stripe Java library.
        // All subsequent API calls made using the Stripe SDK will automatically
        // use this key for authentication.
        Stripe.apiKey = secretKey;
    }
}