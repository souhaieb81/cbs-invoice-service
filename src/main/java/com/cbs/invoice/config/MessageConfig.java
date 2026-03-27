package com.cbs.invoice.config;

import org.springframework.context.MessageSource;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.support.ReloadableResourceBundleMessageSource;
import org.springframework.web.servlet.LocaleResolver;
import org.springframework.web.servlet.i18n.AcceptHeaderLocaleResolver;

import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Locale;

/**
 * Configuration for internationalization (i18n) message sources and locale resolution.
 */
@Configuration
public class MessageConfig {

    /**
     * Creates a MessageSource bean for error messages.
     * Loads messages from /resources/messages/errors_xx.properties files.
     * 
     * @return the configured MessageSource
     */
    @Bean
    public MessageSource messageSource() {
        ReloadableResourceBundleMessageSource messageSource = new ReloadableResourceBundleMessageSource();
        messageSource.setBasename("classpath:messages/errors");
        messageSource.setDefaultEncoding(StandardCharsets.UTF_8.name());
        messageSource.setUseCodeAsDefaultMessage(true);
        messageSource.setCacheSeconds(3600); // Refresh cache every hour
        return messageSource;
    }

    /**
     * Creates a LocaleResolver bean that resolves locale from Accept-Language header.
     * Supports English (en) and French (fr) with French as default.
     * 
     * @return the configured LocaleResolver
     */
    @Bean
    public LocaleResolver localeResolver() {
        AcceptHeaderLocaleResolver localeResolver = new AcceptHeaderLocaleResolver();
        localeResolver.setDefaultLocale(Locale.FRENCH);
        localeResolver.setSupportedLocales(List.of(Locale.FRENCH, Locale.ENGLISH));
        return localeResolver;
    }
}
