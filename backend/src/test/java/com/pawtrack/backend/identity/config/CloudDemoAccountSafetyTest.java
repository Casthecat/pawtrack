package com.pawtrack.backend.identity.config;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import org.springframework.mock.env.MockEnvironment;
import com.pawtrack.backend.identity.repo.UserAccountRepository;
import com.pawtrack.backend.identity.service.IdentityService;
import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.DatabaseMetaData;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class CloudDemoAccountSafetyTest {
    private static final String JDBC = "jdbc:postgresql://localhost:5432/";
    private static final String RENDER_DATABASE = "pawtrack_portfolio_demo_1ri3";

    private MockEnvironment safe() {
        var env = new MockEnvironment();
        env.setActiveProfiles("demo-cloud");
        return env.withProperty("pawtrack.demo.database-acknowledgement", CloudDemoAccounts.ACK)
                .withProperty("spring.datasource.url", JDBC + "pawtrack_portfolio_demo")
                .withProperty("spring.datasource.driver-class-name", "org.postgresql.Driver")
                .withProperty("spring.jpa.hibernate.ddl-auto", "validate")
                .withProperty("spring.flyway.enabled", "true");
    }

    @ParameterizedTest
    @ValueSource(strings = {"pawtrack_portfolio_demo", RENDER_DATABASE,
            "pawtrack_portfolio_demo_0123456789abcdef0123456789abcdef"})
    void approvedUrlAndMatchingCatalogReachFixtureChecks(String database) throws Exception {
        var env = safe().withProperty("spring.datasource.url", JDBC + database);
        var accounts = mock(UserAccountRepository.class);
        var source = mock(DataSource.class);
        var connection = postgres(JDBC + database, database);
        when(source.getConnection()).thenReturn(connection);

        new CloudDemoAccounts().seedCloudDemoAccounts(mock(IdentityService.class), accounts, source, env).run();

        verify(accounts, atLeastOnce()).findByEmail(anyString());
    }

    @ParameterizedTest
    @ValueSource(strings = {"jdbc:h2:mem:demo", JDBC + "pawtrack", JDBC + "production",
            JDBC + "pawtrack_portfolio_demo_prod", JDBC + "pawtrack_portfolio_demo_1ri4",
            JDBC + RENDER_DATABASE + "_backup", JDBC + RENDER_DATABASE + "?currentSchema=real_data",
            JDBC + "pawtrack_portfolio_demo?currentSchema=real_data"})
    void unsafeDatasourceIsRejectedBeforeInitialization(String url) {
        var env = safe().withProperty("spring.datasource.url", url);
        new ApplicationContextRunner().withInitializer(context -> context.setEnvironment(env))
                .withUserConfiguration(CloudDemoAccounts.class).run(context -> {
                    assertNotNull(context.getStartupFailure());
                    assertTrue(context.getStartupFailure().getMessage().contains("refusing known-password provisioning"));
                });
    }

    @ParameterizedTest
    @ValueSource(strings = {"pawtrack.demo.database-acknowledgement", "spring.jpa.hibernate.ddl-auto",
            "spring.flyway.enabled", "spring.datasource.driver-class-name"})
    void missingOrChangedSafetyConditionRefusesProvisioning(String property) {
        assertThrows(IllegalStateException.class, () -> CloudDemoAccounts.validateConfiguration(safe().withProperty(property, "false")));
    }

    @ParameterizedTest @ValueSource(strings = {"default", "production", "test", "demo"})
    void ordinaryProfilesDoNotRegisterCloudSeeder(String profile) {
        new ApplicationContextRunner().withUserConfiguration(CloudDemoAccounts.class)
                .withPropertyValues("spring.profiles.active=" + profile).run(context -> {
                    assertNull(context.getStartupFailure());
                    assertFalse(context.containsBean("seedCloudDemoAccounts"));
                });
        var mixed = safe(); mixed.setActiveProfiles("demo-cloud", profile);
        assertThrows(IllegalStateException.class, () -> CloudDemoAccounts.validateConfiguration(mixed));
    }

    @Test void actualConnectionMustMatchBeforeAnyKnownAccountIsCreated() throws Exception {
        var connection = postgres(JDBC + "ordinary_database", "pawtrack_portfolio_demo");
        assertNoProvisioning(connection, safe());
    }

    @ParameterizedTest
    @NullSource
    @ValueSource(strings = {"pawtrack", "production", "pawtrack_portfolio_demo_1ri4", "pawtrack_portfolio_demo"})
    void renderUrlRequiresItsExactCatalogBeforeSeeding(String catalog) throws Exception {
        var connection = postgres(JDBC + RENDER_DATABASE, catalog);
        assertNoProvisioning(connection, safe().withProperty("spring.datasource.url", JDBC + RENDER_DATABASE));
    }

    private Connection postgres(String url, String catalog) throws Exception {
        var connection = mock(Connection.class);
        var metadata = mock(DatabaseMetaData.class);
        when(connection.getMetaData()).thenReturn(metadata);
        when(metadata.getDatabaseProductName()).thenReturn("PostgreSQL");
        when(metadata.getURL()).thenReturn(url);
        when(connection.getCatalog()).thenReturn(catalog);
        return connection;
    }

    private void assertNoProvisioning(Connection connection, MockEnvironment env) throws Exception {
        var source = mock(DataSource.class);
        when(source.getConnection()).thenReturn(connection);
        var identity = mock(IdentityService.class); var accounts = mock(UserAccountRepository.class);
        var runner = new CloudDemoAccounts().seedCloudDemoAccounts(identity, accounts, source, env);
        assertThrows(IllegalStateException.class, () -> runner.run());
        verifyNoInteractions(identity, accounts);
        verify(connection).close();
    }
}
