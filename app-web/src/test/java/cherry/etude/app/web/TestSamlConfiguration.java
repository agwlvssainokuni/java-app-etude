/*
 * Copyright 2026 agwlvssainokuni
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package cherry.etude.app.web;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.cert.CertificateException;
import java.security.cert.CertificateFactory;
import java.security.cert.X509Certificate;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.security.saml2.core.Saml2X509Credential;
import org.springframework.security.saml2.provider.service.registration.InMemoryRelyingPartyRegistrationRepository;
import org.springframework.security.saml2.provider.service.registration.RelyingPartyRegistration;
import org.springframework.security.saml2.provider.service.registration.RelyingPartyRegistrationRepository;

/**
 * 試験用の SAML の設定。本番の設定は起動時に Keycloak の IdP のメタデータを読むので、試験では IdP を手で定義する
 * （Spring Boot の自動構成は、この Bean があると働かない）。
 */
@TestConfiguration(proxyBeanMethods = false)
public class TestSamlConfiguration {

    @Bean
    RelyingPartyRegistrationRepository relyingPartyRegistrationRepository() {
        Saml2X509Credential verification = Saml2X509Credential.verification(certificate());
        RelyingPartyRegistration registration = RelyingPartyRegistration.withRegistrationId("keycloak")
                .assertingPartyMetadata(party -> party
                        .entityId("http://localhost:18180/realms/etude")
                        .singleSignOnServiceLocation("http://localhost:18180/realms/etude/protocol/saml")
                        .verificationX509Credentials(c -> c.add(verification)))
                .build();
        return new InMemoryRelyingPartyRegistrationRepository(registration);
    }

    private static X509Certificate certificate() {
        try (InputStream in = Files.newInputStream(Path.of("../config/saml/sp-signing.crt"))) {
            return (X509Certificate) CertificateFactory.getInstance("X.509").generateCertificate(in);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        } catch (CertificateException e) {
            throw new IllegalStateException(e);
        }
    }
}
