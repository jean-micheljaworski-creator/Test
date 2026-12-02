package com.freschesolutions.custordmng.tool;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import javax.sql.DataSource;

import org.springframework.web.context.request.RequestAttributes;
import org.springframework.web.context.request.RequestContextHolder;

/**
 * This implementation uses Spring's RequestContextHolder for request-scoped data
 * and static maps for application-scoped data like datasources.
 */
public class UserRequestContext {

    private static final String LIBRARY_ATTRIBUTE = "library";
    private static final String USERNAME_ATTRIBUTE = "username";
    // Application-scoped map to store datasources by username and library
    private static final Map<String, DataSource> APPLICATION_DATASOURCES = new ConcurrentHashMap<>();

    /**
     * Sets the library for the current request.
     * Does nothing if no request context is available.
     *
     * @param value the library name
     * @return true if the library was set, false if no request context is available
     */
    public static boolean setLibrary(String value) {
        try {
            RequestContextHolder.currentRequestAttributes()
                    .setAttribute(LIBRARY_ATTRIBUTE, value, RequestAttributes.SCOPE_REQUEST);
            return true;
        } catch (IllegalStateException e) {
            // No request context available
            return false;
        }
    }

    /**
     * Gets the library for the current request.
     *
     * @return the library name, or empty string if not set
     */
    public static String getLibrary() {
        try {
            String library = (String) RequestContextHolder.currentRequestAttributes()
                    .getAttribute(LIBRARY_ATTRIBUTE, RequestAttributes.SCOPE_REQUEST);
            return library != null ? library : "";
        } catch (IllegalStateException e) {
            // No request context available
            return "";
        }
    }

    /**
     * Clears the library for the current request.
     * Does nothing if no request context is available.
     */
    public static void clearLibraries() {
        try {
            RequestContextHolder.currentRequestAttributes()
                    .removeAttribute(LIBRARY_ATTRIBUTE, RequestAttributes.SCOPE_REQUEST);
        } catch (IllegalStateException e) {
            // No request context available, so nothing to clear
        }
    }

    /**
     * Creates a key for the datasource map based on username and library.
     *
     * @param username the username
     * @return the key
     */
    private static String createDatasourceKey(String username) {
        String library = getLibrary();
        return username + ":" + library;
    }

    /**
     * Sets the datasource for the specified username in the application context.
     * The datasource is stored with a key that combines username and library.
     *
     * @param username the username
     * @param dataSource the datasource
     */
    public static void setDatasource(String username, DataSource dataSource) {
        String key = createDatasourceKey(username);
        APPLICATION_DATASOURCES.put(key, dataSource);
    }

    /**
     * Gets the datasource for the specified username from the application context.
     * The datasource is retrieved using a key that combines username and library.
     *
     * @param username the username
     * @return the datasource, or null if not found
     */
    public static DataSource getDatasource(String username) {
        String key = createDatasourceKey(username);
        return APPLICATION_DATASOURCES.get(key);
    }

    /**
     * Clears all datasources for the application.
     * This method should be called when the application is shutting down.
     */
    public static void clearDatasources() {
        APPLICATION_DATASOURCES.clear();
    }

    /**
     * Sets the username for the current request.
     * Does nothing if no request context is available.
     *
     * @param value the username
     * @return true if the username was set, false if no request context is available
     */
    public static boolean setUsername(String value) {
        try {
            RequestContextHolder.currentRequestAttributes()
                    .setAttribute(USERNAME_ATTRIBUTE, value, RequestAttributes.SCOPE_REQUEST);
            return true;
        } catch (IllegalStateException e) {
            // No request context available
            return false;
        }
    }

    /**
     * Gets the username for the current request.
     *
     * @return the username, or empty string if not set
     */
    public static String getUsername() {
        try {
            String username = (String) RequestContextHolder.currentRequestAttributes()
                    .getAttribute(USERNAME_ATTRIBUTE, RequestAttributes.SCOPE_REQUEST);
            return username != null ? username : "";
        } catch (IllegalStateException e) {
            // No request context available
            return "";
        }
    }

    /**
     * Checks if a request context is currently available.
     *
     * @return true if a request context is available, false otherwise
     */
    public static boolean isRequestContextAvailable() {
        try {
            RequestContextHolder.currentRequestAttributes();
            return true;
        } catch (IllegalStateException e) {
            return false;
        }
    }

    /**
     * Clears the username for the current request.
     * Does nothing if no request context is available.
     */
    public static void clearUsername() {
        try {
            RequestContextHolder.currentRequestAttributes()
                    .removeAttribute(USERNAME_ATTRIBUTE, RequestAttributes.SCOPE_REQUEST);
        } catch (IllegalStateException e) {
            // No request context available, so nothing to clear
        }
    }
}
