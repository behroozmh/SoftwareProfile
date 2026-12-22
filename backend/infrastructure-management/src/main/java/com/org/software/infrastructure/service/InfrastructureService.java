package com.org.software.infrastructure.service;

import com.org.software.audit.service.AuditService;
import com.org.software.common.exception.BadRequestException;
import com.org.software.common.exception.ConflictException;
import com.org.software.common.exception.ResourceNotFoundException;
import com.org.software.common.security.CurrentUserProvider;
import com.org.software.infrastructure.dto.InfrastructureDtos.ApiItemResponse;
import com.org.software.infrastructure.dto.InfrastructureDtos.ApiRequest;
import com.org.software.infrastructure.dto.InfrastructureDtos.DatabaseRequest;
import com.org.software.infrastructure.dto.InfrastructureDtos.DatabaseResponse;
import com.org.software.infrastructure.dto.InfrastructureDtos.EnvironmentRequest;
import com.org.software.infrastructure.dto.InfrastructureDtos.EnvironmentResponse;
import com.org.software.infrastructure.dto.InfrastructureDtos.EnvironmentServerLinkRequest;
import com.org.software.infrastructure.dto.InfrastructureDtos.InfrastructureResponse;
import com.org.software.infrastructure.dto.InfrastructureDtos.LinkedServerResponse;
import com.org.software.infrastructure.dto.InfrastructureDtos.ServerRequest;
import com.org.software.infrastructure.dto.InfrastructureDtos.ServerResponse;
import com.org.software.infrastructure.entity.EnvironmentServer;
import com.org.software.infrastructure.entity.Server;
import com.org.software.infrastructure.entity.SoftwareApi;
import com.org.software.infrastructure.entity.SoftwareDatabase;
import com.org.software.infrastructure.entity.SoftwareEnvironment;
import com.org.software.infrastructure.repository.EnvironmentServerRepository;
import com.org.software.infrastructure.repository.ServerRepository;
import com.org.software.infrastructure.repository.SoftwareApiRepository;
import com.org.software.infrastructure.repository.SoftwareDatabaseRepository;
import com.org.software.infrastructure.repository.SoftwareEnvironmentRepository;
import com.org.software.software.service.SoftwareLookupService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
public class InfrastructureService {

    private final SoftwareEnvironmentRepository environmentRepository;
    private final ServerRepository serverRepository;
    private final EnvironmentServerRepository environmentServerRepository;
    private final SoftwareDatabaseRepository databaseRepository;
    private final SoftwareApiRepository apiRepository;
    private final SoftwareLookupService softwareLookupService;
    private final AuditService auditService;
    private final CurrentUserProvider currentUserProvider;

    public InfrastructureService(SoftwareEnvironmentRepository environmentRepository,
                                 ServerRepository serverRepository,
                                 EnvironmentServerRepository environmentServerRepository,
                                 SoftwareDatabaseRepository databaseRepository,
                                 SoftwareApiRepository apiRepository,
                                 SoftwareLookupService softwareLookupService,
                                 AuditService auditService, CurrentUserProvider currentUserProvider) {
        this.environmentRepository = environmentRepository;
        this.serverRepository = serverRepository;
        this.environmentServerRepository = environmentServerRepository;
        this.databaseRepository = databaseRepository;
        this.apiRepository = apiRepository;
        this.softwareLookupService = softwareLookupService;
        this.auditService = auditService;
        this.currentUserProvider = currentUserProvider;
    }

    @Transactional(readOnly = true)
    public InfrastructureResponse getInfrastructure(UUID softwareId) {
        softwareLookupService.requireActive(softwareId);
        List<EnvironmentResponse> environments = environmentRepository
                .findBySoftwareIdAndIsActiveTrueOrderByCreatedDateAsc(softwareId)
                .stream().map(this::toEnvironmentResponse).toList();
        List<ServerResponse> servers = serverRepository.findByIsActiveTrueOrderByHostnameAsc()
                .stream().map(this::toServerResponse).toList();
        List<DatabaseResponse> databases = databaseRepository
                .findBySoftwareIdAndIsActiveTrueOrderByCreatedDateAsc(softwareId)
                .stream().map(this::toDatabaseResponse).toList();
        List<ApiItemResponse> apis = apiRepository
                .findBySoftwareIdAndIsActiveTrueOrderByCreatedDateAsc(softwareId)
                .stream().map(this::toApiResponse).toList();
        return new InfrastructureResponse(softwareId, environments, servers, databases, apis);
    }

    @Transactional
    public EnvironmentResponse createEnvironment(EnvironmentRequest request) {
        softwareLookupService.requireActive(request.softwareId());
        if (environmentRepository.existsBySoftwareIdAndEnvironmentNameIgnoreCaseAndIsActiveTrue(
                request.softwareId(), request.environmentName())) {
            throw new ConflictException("محیط با این نام برای نرم‌افزار ثبت شده است");
        }
        SoftwareEnvironment environment = new SoftwareEnvironment();
        environment.setSoftwareId(request.softwareId());
        environment.setEnvironmentName(request.environmentName());
        environment.setEnvironmentType(request.environmentType());
        environment.setDeploymentMethod(request.deploymentMethod());
        environment.setServiceStatus(request.serviceStatus());
        environment.setDescription(request.description());
        environment.setIsActive(true);
        environment.setCreatedBy(currentUserProvider.username());
        environment.setLastModifiedBy(currentUserProvider.username());
        SoftwareEnvironment saved = environmentRepository.save(environment);
        auditService.record("SoftwareEnvironment", saved.getId(), "INSERT", null, auditMap(saved));
        return toEnvironmentResponse(saved);
    }

    @Transactional
    public ServerResponse createServer(ServerRequest request) {
        Server server = new Server();
        server.setHostname(request.hostname());
        server.setIpAddress(request.ipAddress());
        server.setCpu(request.cpu());
        server.setRam(request.ram());
        server.setStorage(request.storage());
        server.setOperatingSystem(request.operatingSystem());
        server.setPort(request.port());
        server.setDomain(request.domain());
        server.setIsActive(true);
        server.setCreatedBy(currentUserProvider.username());
        server.setLastModifiedBy(currentUserProvider.username());
        Server saved = serverRepository.save(server);
        auditService.record("Server", saved.getId(), "INSERT", null, auditMap(saved));
        return toServerResponse(saved);
    }

    @Transactional
    public LinkedServerResponse linkServer(UUID environmentId, EnvironmentServerLinkRequest request) {
        SoftwareEnvironment environment = environmentRepository.findByIdAndIsActiveTrue(environmentId)
                .orElseThrow(() -> new ResourceNotFoundException("SoftwareEnvironment", environmentId));
        serverRepository.findByIdAndIsActiveTrue(request.serverId())
                .orElseThrow(() -> new ResourceNotFoundException("Server", request.serverId()));
        EnvironmentServer link = environmentServerRepository
                .findByEnvironmentIdAndServerIdAndIsActiveTrue(environmentId, request.serverId())
                .orElseGet(() -> {
                    EnvironmentServer created = new EnvironmentServer();
                    created.setEnvironmentId(environmentId);
                    created.setServerId(request.serverId());
                    created.setIsActive(true);
                    created.setCreatedBy(currentUserProvider.username());
                    return created;
                });
        link.setRoleInEnvironment(request.roleInEnvironment());
        link.setLastModifiedBy(currentUserProvider.username());
        EnvironmentServer saved = environmentServerRepository.save(link);
        auditService.record("EnvironmentServer", saved.getId(), "UPDATE", null,
                Map.of("environmentId", environmentId, "serverId", request.serverId(),
                        "roleInEnvironment", String.valueOf(request.roleInEnvironment())));
        return new LinkedServerResponse(saved.getId(), saved.getEnvironmentId(), saved.getServerId(),
                saved.getRoleInEnvironment(), saved.getCreatedDate());
    }

    @Transactional
    public DatabaseResponse createDatabase(DatabaseRequest request) {
        softwareLookupService.requireActive(request.softwareId());
        if (request.serverId() != null) {
            serverRepository.findByIdAndIsActiveTrue(request.serverId())
                    .orElseThrow(() -> new ResourceNotFoundException("Server", request.serverId()));
        }
        SoftwareDatabase database = new SoftwareDatabase();
        database.setSoftwareId(request.softwareId());
        database.setDbName(request.dbName());
        database.setDbType(request.dbType());
        database.setDbVersion(request.dbVersion());
        database.setServerId(request.serverId());
        database.setIsActive(true);
        database.setCreatedBy(currentUserProvider.username());
        database.setLastModifiedBy(currentUserProvider.username());
        SoftwareDatabase saved = databaseRepository.save(database);
        auditService.record("SoftwareDatabase", saved.getId(), "INSERT", null,
                Map.of("softwareId", saved.getSoftwareId(), "dbName", saved.getDbName()));
        return toDatabaseResponse(saved);
    }

    @Transactional
    public ApiItemResponse createApi(ApiRequest request) {
        softwareLookupService.requireActive(request.softwareId());
        SoftwareApi api = new SoftwareApi();
        api.setSoftwareId(request.softwareId());
        api.setApiName(request.apiName());
        api.setDirection(request.direction());
        api.setProtocol(request.protocol());
        api.setEndpoint(request.endpoint());
        api.setDescription(request.description());
        api.setIsActive(true);
        api.setCreatedBy(currentUserProvider.username());
        api.setLastModifiedBy(currentUserProvider.username());
        SoftwareApi saved = apiRepository.save(api);
        auditService.record("SoftwareApi", saved.getId(), "INSERT", null,
                Map.of("softwareId", saved.getSoftwareId(), "apiName", saved.getApiName()));
        return toApiResponse(saved);
    }

    private EnvironmentResponse toEnvironmentResponse(SoftwareEnvironment environment) {
        List<ServerResponse> servers = environmentServerRepository
                .findByEnvironmentIdAndIsActiveTrue(environment.getId()).stream()
                .map(link -> serverRepository.findByIdAndIsActiveTrue(link.getServerId())
                        .map(server -> new ServerResponse(server.getId(), server.getHostname(), server.getIpAddress(),
                                server.getCpu(), server.getRam(), server.getStorage(), server.getOperatingSystem(),
                                server.getPort(), server.getDomain(), link.getRoleInEnvironment(), server.getIsActive()))
                        .orElse(null))
                .filter(java.util.Objects::nonNull)
                .toList();
        return new EnvironmentResponse(environment.getId(), environment.getSoftwareId(),
                environment.getEnvironmentName(), environment.getEnvironmentType(),
                environment.getDeploymentMethod(), environment.getServiceStatus(), environment.getDescription(),
                environment.getIsActive(), servers);
    }

    private ServerResponse toServerResponse(Server server) {
        return new ServerResponse(server.getId(), server.getHostname(), server.getIpAddress(), server.getCpu(),
                server.getRam(), server.getStorage(), server.getOperatingSystem(), server.getPort(),
                server.getDomain(), null, server.getIsActive());
    }

    private DatabaseResponse toDatabaseResponse(SoftwareDatabase database) {
        return new DatabaseResponse(database.getId(), database.getSoftwareId(), database.getDbName(),
                database.getDbType(), database.getDbVersion(), database.getServerId(), database.getIsActive());
    }

    private ApiItemResponse toApiResponse(SoftwareApi api) {
        return new ApiItemResponse(api.getId(), api.getSoftwareId(), api.getApiName(), api.getDirection(),
                api.getProtocol(), api.getEndpoint(), api.getDescription(), api.getIsActive());
    }

    private Map<String, Object> auditMap(SoftwareEnvironment environment) {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("softwareId", environment.getSoftwareId());
        map.put("environmentName", environment.getEnvironmentName());
        map.put("environmentType", environment.getEnvironmentType());
        return map;
    }

    private Map<String, Object> auditMap(Server server) {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("hostname", server.getHostname());
        map.put("ipAddress", server.getIpAddress());
        return map;
    }
}
