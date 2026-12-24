package ust.servicetool.service.security.domain.service.impl;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class Sha256HashServiceImplTest {

    private final Sha256HashServiceImpl hashService = new Sha256HashServiceImpl();

    @Test
    void hash_shouldReturnSha256Hash_whenStringIsNotNull() {
        var result = hashService.hash("test");

        assertThat(result)
                .isEqualTo("9f86d081884c7d659a2feaa0c55ad015a3bf4f1b2b0b822cd15d6c15b0f00a08");
    }

    @Test
    void hash_shouldReturnNull_whenStringIsNull() {
        var result = hashService.hash(null);

        assertThat(result).isNull();
    }

    @Test
    void hash_shouldReturnDifferentHashes_whenStringsAreDifferent() {
        var firstHash = hashService.hash("test1");
        var secondHash = hashService.hash("test2");

        assertThat(firstHash).isNotEqualTo(secondHash);
    }

    @Test
    void hash_shouldReturnSameHash_whenStringsAreEqual() {
        var firstHash = hashService.hash("test");
        var secondHash = hashService.hash("test");

        assertThat(firstHash).isEqualTo(secondHash);
    }

    @Test
    void hash_shouldReturnHash_whenStringContainsNonAsciiCharacters() {
        var result = hashService.hash("Привіт světe");

        assertThat(result)
                .isEqualTo("ee3c0896ecf71e54523c7c126673d149f7a065e87f41bdc48314a86adabb0f54");
    }
}
