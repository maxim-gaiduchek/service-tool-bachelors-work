package ust.servicetool.service.security.domain.exception;

import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import tools.jackson.databind.ObjectMapper;
import ust.servicetool.common.services.domain.error.ErrorParamEntityType;
import ust.servicetool.service.security.configuration.AbstractIntegrationTest;
import ust.servicetool.service.security.domain.auth.UserAuth;
import ust.servicetool.service.security.domain.auth.exception.dto.param.UserAuthErrorParamDto;
import ust.servicetool.service.security.domain.auth.repository.UserAuthRepository;

import static org.assertj.core.api.Assertions.assertThat;
import static ust.servicetool.service.security.domain.auth.datafactory.UserAuthTestData.createTestUserAuth;

class ErrorParamMapperIT extends AbstractIntegrationTest {

    private static final int USER_AUTH_INDEX = 30;

    @Autowired
    private ErrorParamMapper errorParamMapper;
    @Autowired
    private UserAuthRepository userAuthRepository;
    @Autowired
    private EntityManager entityManager;
    @Autowired
    private ObjectMapper objectMapper;

    private UserAuth userAuth;

    @BeforeEach
    void setUp() {
        userAuthRepository.deleteAll();
        userAuth = userAuthRepository.save(createTestUserAuth(USER_AUTH_INDEX, true));

        entityManager.flush();
        entityManager.clear();
    }

    @Test
    void mapToParamDto_shouldReturnUserAuthParamWithoutCredentials() throws Exception {
        var savedUserAuth = userAuthRepository.findById(userAuth.getId()).orElseThrow();

        var paramDto = errorParamMapper.mapToParamDto(savedUserAuth);

        assertThat(paramDto).isInstanceOf(UserAuthErrorParamDto.class);
        var userAuthParam = (UserAuthErrorParamDto) paramDto;
        assertThat(userAuthParam.getEntityType()).isEqualTo(ErrorParamEntityType.ENTITY);
        assertThat(userAuthParam.getEntityClass()).isEqualTo("USER_AUTH");
        assertThat(userAuthParam.getId()).isEqualTo(userAuth.getId());
        assertThat(userAuthParam.getUserId()).isEqualTo(userAuth.getUserId());
        assertThat(userAuthParam.getAuthEnabled()).isTrue();
        assertThat(objectMapper.readTree(objectMapper.writeValueAsString(paramDto)).propertyNames())
                .containsExactlyInAnyOrder("entityType", "entityClass", "id", "userId", "authEnabled");
    }
}
