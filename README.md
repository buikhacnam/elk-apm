# ELK Stack with APM Server architecture
This document explains how the Elasticsearch, Logstash, Kibana (ELK) stack and APM Server work together in the microservices architecture to provide centralized logging, distributed tracing, and observability.

## Table of Contents

1. [Overview](#overview)
2. [Architecture Components](#architecture-components)
3. [Data Flow Diagrams](#data-flow-diagrams)
4. [Logging Flow](#logging-flow)
5. [Tracing Flow](#tracing-flow)
6. [Correlation ID Propagation](#correlation-id-propagation)
7. [Component Details](#component-details)
8. [Configuration Summary](#configuration-summary)

---

## Overview

The ELK stack provides:
- **Centralized Logging**: All application logs from microservices are collected, processed, and stored in Elasticsearch
- **Distributed Tracing**: OpenTelemetry traces are collected via APM Server and stored in Elasticsearch
- **Observability**: Kibana provides visualization and analysis of logs and traces
- **Request Correlation**: Correlation IDs track requests across service boundaries

---

## Architecture Components

### High-Level Architecture

```mermaid
graph TB
    subgraph MS[" "]
        direction TB
        US["User Service<br/>Port 8081"]
        OS["Order Service<br/>Port 8083"]
    end
    
    subgraph ELK[" "]
        direction TB
        LS["Logstash<br/>Port 5000"]
        APM["APM Server<br/>Port 8200"]
        ES["Elasticsearch<br/>Port 9200"]
        KB["Kibana<br/>Port 5601"]
    end
    
    US -->|"JSON Logs<br/>TCP"| LS
    OS -->|"JSON Logs<br/>TCP"| LS
    
    US -->|"OTLP Traces<br/>HTTP"| APM
    OS -->|"OTLP Traces<br/>HTTP"| APM
    
    LS -->|"Processed<br/>Logs"| ES
    APM -->|"Traces"| ES
    
    KB -->|"Query"| ES
    APM -.->|"Metadata"| KB
    
    style US fill:#1976D2,stroke:#0D47A1,stroke-width:3px,color:#fff,font-size:14px
    style OS fill:#1976D2,stroke:#0D47A1,stroke-width:3px,color:#fff,font-size:14px
    style LS fill:#E65100,stroke:#BF360C,stroke-width:3px,color:#fff,font-size:14px
    style ES fill:#2E7D32,stroke:#1B5E20,stroke-width:3px,color:#fff,font-size:14px
    style KB fill:#6A1B9A,stroke:#4A148C,stroke-width:3px,color:#fff,font-size:14px
    style APM fill:#00838F,stroke:#004D40,stroke-width:3px,color:#fff,font-size:14px
    style MS fill:transparent,stroke:transparent
    style ELK fill:transparent,stroke:transparent
```

---

## Data Flow Diagrams

### Complete Data Flow

```mermaid
sequenceDiagram
    autonumber
    participant C as Client
    participant OS as Order Service
    participant US as User Service
    participant LB as Logback
    participant LS as Logstash
    participant APM as APM Server
    participant ES as Elasticsearch
    participant KB as Kibana
    
    C->>OS: HTTP Request<br/>X-Correlation-ID
    
    Note over OS: CorrelationIdFilter<br/>Extract/Generate ID<br/>RequestLoggingInterceptor<br/>Log Request<br/>OpenTelemetry<br/>Create Span
    
    OS->>US: HTTP Request<br/>X-Correlation-ID<br/>traceparent header
    
    Note over US: CorrelationIdFilter<br/>Extract ID<br/>RequestLoggingInterceptor<br/>Log Request<br/>OpenTelemetry<br/>Create Child Span
    
    US-->>OS: HTTP Response
    OS-->>C: HTTP Response
    
    Note over OS,US: Async Logging
    OS->>LB: Application Logs<br/>JSON with correlationId
    US->>LB: Application Logs<br/>JSON with correlationId
    LB->>LS: TCP Connection<br/>Port 5000
    
    Note over OS,US: Trace Export
    OS->>APM: OTLP Traces<br/>HTTP Port 4318
    US->>APM: OTLP Traces<br/>HTTP Port 4318
    
    LS->>ES: Processed Logs<br/>app-logs-{service}-{date}
    APM->>ES: Traces<br/>traces-apm-*
    
    KB->>ES: Query<br/>Logs & Traces
    KB-->>C: Visualize<br/>Dashboards
```

---

## Logging Flow

### Detailed Logging Pipeline

```mermaid
graph TB
    subgraph APP["APPLICATION LAYER"]
        direction TB
        A1["HTTP Request"]
        A2["CorrelationIdFilter<br/>Extract/Generate ID"]
        A3["RequestLoggingInterceptor<br/>Log Request Start"]
        A4["Business Logic"]
        A5["Logger.info/error"]
    end
    
    subgraph LOG["LOGGING FRAMEWORK"]
        direction TB
        L1["SLF4J Logger"]
        L2["Logback"]
        L3["LogstashEncoder<br/>Add MDC Fields"]
        L4["LogstashTcpSocketAppender<br/>Send JSON via TCP"]
    end
    
    subgraph LST["LOGSTASH PROCESSING"]
        direction TB
        LS1["TCP Input<br/>Port 5000"]
        LS2["Filter Pipeline"]
        LS3["Field Extraction"]
        LS4["Index Routing"]
    end
    
    subgraph ES["ELASTICSEARCH"]
        direction LR
        ES1["app-logs-user-service<br/>YYYY.MM.dd"]
        ES2["app-logs-order-service<br/>YYYY.MM.dd"]
    end
    
    A1 --> A2
    A2 -->|"Set MDC<br/>correlationId"| A3
    A3 -->|"Log<br/>Request Start"| A4
    A4 --> A5
    A5 --> L1
    L1 --> L2
    L2 --> L3
    L3 -->|"Add MDC<br/>Fields"| L4
    L4 -->|"JSON<br/>TCP"| LS1
    LS1 --> LS2
    LS2 --> LS3
    LS3 --> LS4
    LS4 --> ES1
    LS4 --> ES2
    
    style A1 fill:#1976D2,stroke:#0D47A1,stroke-width:3px,color:#fff,font-size:13px
    style A2 fill:#F57C00,stroke:#E65100,stroke-width:3px,color:#fff,font-size:13px
    style A3 fill:#F57C00,stroke:#E65100,stroke-width:3px,color:#fff,font-size:13px
    style A4 fill:#1976D2,stroke:#0D47A1,stroke-width:3px,color:#fff,font-size:13px
    style A5 fill:#1976D2,stroke:#0D47A1,stroke-width:3px,color:#fff,font-size:13px
    style L1 fill:#388E3C,stroke:#2E7D32,stroke-width:3px,color:#fff,font-size:13px
    style L2 fill:#388E3C,stroke:#2E7D32,stroke-width:3px,color:#fff,font-size:13px
    style L3 fill:#388E3C,stroke:#2E7D32,stroke-width:3px,color:#fff,font-size:13px
    style L4 fill:#388E3C,stroke:#2E7D32,stroke-width:3px,color:#fff,font-size:13px
    style LS1 fill:#F9A825,stroke:#F57C00,stroke-width:3px,color:#fff,font-size:13px
    style LS2 fill:#F9A825,stroke:#F57C00,stroke-width:3px,color:#fff,font-size:13px
    style LS3 fill:#F9A825,stroke:#F57C00,stroke-width:3px,color:#fff,font-size:13px
    style LS4 fill:#F9A825,stroke:#F57C00,stroke-width:3px,color:#fff,font-size:13px
    style ES1 fill:#2E7D32,stroke:#1B5E20,stroke-width:3px,color:#fff,font-size:13px
    style ES2 fill:#2E7D32,stroke:#1B5E20,stroke-width:3px,color:#fff,font-size:13px
    style APP fill:transparent,stroke:#1976D2,stroke-width:2px,stroke-dasharray: 5 5
    style LOG fill:transparent,stroke:#388E3C,stroke-width:2px,stroke-dasharray: 5 5
    style LST fill:transparent,stroke:#F9A825,stroke-width:2px,stroke-dasharray: 5 5
    style ES fill:transparent,stroke:#2E7D32,stroke-width:2px,stroke-dasharray: 5 5
```

### Logging Components Explained

#### 1. **CorrelationIdFilter** (Filter Chain)
- **Location**: Runs first in the filter chain (before security filters)
- **Purpose**: Extracts or generates correlation ID from HTTP headers
- **Headers Checked**: `X-Correlation-ID`, `X-Request-ID`
- **Action**: 
  - Sets correlation ID in MDC (Mapped Diagnostic Context)
  - Adds correlation ID to response headers
  - Cleans up MDC after request completes

#### 2. **RequestLoggingInterceptor** (Spring MVC)
- **Purpose**: Logs HTTP request/response lifecycle
- **Logs**:
  - Request start: method, URI, correlation ID
  - Request completion: status, duration, correlation ID
  - Errors: exception details with correlation ID

#### 3. **Logback Configuration** (`logback-spring.xml`)
- **Console Appender**: Logs to stdout with JSON encoding
- **Logstash TCP Appender**: Sends logs to Logstash via TCP (port 5000)
- **Async Appender**: Wraps Logstash appender for better performance
- **MDC Fields Included**: `correlationId`, `traceId`, `spanId`
- **Custom Fields**: `service`, `environment`

#### 4. **Logstash Processing** (`logstash.conf`)
- **Input**: TCP on port 5000 (JSON lines codec)
- **Filters**:
  - Extracts correlation ID from MDC or headers
  - Extracts trace context from W3C traceparent header
  - Normalizes service names
  - Adds environment tags
- **Output**: Elasticsearch with daily indices (`app-logs-{service}-{date}`)

---

## Tracing Flow

### Distributed Tracing Pipeline

```mermaid
graph TB
    subgraph APP["APPLICATION LAYER"]
        direction TB
        T1["HTTP Request"]
        T2["OpenTelemetry SDK"]
        T3["Span Creation"]
        T4["Context Propagation"]
        T5["WebClient Filter<br/>Inject traceparent"]
    end
    
    subgraph CFG["TRACING CONFIG"]
        direction TB
        TC1["OpenTelemetry Bean"]
        TC2["OTLP Exporter<br/>Config"]
        TC3["Global Registration"]
    end
    
    subgraph APM["APM SERVER"]
        direction TB
        APM1["OTLP HTTP<br/>Port 4318"]
        APM2["OTLP gRPC<br/>Port 4317"]
        APM3["Trace Processing"]
    end
    
    subgraph ES["ELASTICSEARCH"]
        ES1["APM Traces<br/>traces-apm-*"]
    end
    
    T1 --> T2
    T2 --> T3
    T3 --> T4
    T4 -->|"W3C Trace<br/>Context"| T5
    T5 -.->|"traceparent<br/>header"| T1
    
    T2 --> TC1
    TC1 --> TC2
    TC2 --> TC3
    TC3 -->|"OTLP<br/>HTTP"| APM1
    TC3 -->|"OTLP<br/>gRPC"| APM2
    
    APM1 --> APM3
    APM2 --> APM3
    APM3 --> ES1
    
    style T1 fill:#1976D2,stroke:#0D47A1,stroke-width:3px,color:#fff,font-size:13px
    style T2 fill:#F57C00,stroke:#E65100,stroke-width:3px,color:#fff,font-size:13px
    style T3 fill:#F57C00,stroke:#E65100,stroke-width:3px,color:#fff,font-size:13px
    style T4 fill:#F57C00,stroke:#E65100,stroke-width:3px,color:#fff,font-size:13px
    style T5 fill:#F57C00,stroke:#E65100,stroke-width:3px,color:#fff,font-size:13px
    style TC1 fill:#388E3C,stroke:#2E7D32,stroke-width:3px,color:#fff,font-size:13px
    style TC2 fill:#388E3C,stroke:#2E7D32,stroke-width:3px,color:#fff,font-size:13px
    style TC3 fill:#388E3C,stroke:#2E7D32,stroke-width:3px,color:#fff,font-size:13px
    style APM1 fill:#00838F,stroke:#004D40,stroke-width:3px,color:#fff,font-size:13px
    style APM2 fill:#00838F,stroke:#004D40,stroke-width:3px,color:#fff,font-size:13px
    style APM3 fill:#00838F,stroke:#004D40,stroke-width:3px,color:#fff,font-size:13px
    style ES1 fill:#2E7D32,stroke:#1B5E20,stroke-width:3px,color:#fff,font-size:13px
    style APP fill:transparent,stroke:#1976D2,stroke-width:2px,stroke-dasharray: 5 5
    style CFG fill:transparent,stroke:#388E3C,stroke-width:2px,stroke-dasharray: 5 5
    style APM fill:transparent,stroke:#00838F,stroke-width:2px,stroke-dasharray: 5 5
    style ES fill:transparent,stroke:#2E7D32,stroke-width:2px,stroke-dasharray: 5 5
```

### Tracing Components Explained

#### 1. **TracingConfig** (Spring Configuration)
- **Purpose**: Configures OpenTelemetry SDK
- **Configuration**:
  - Service name: `user-service` or `order-service`
  - OTLP endpoint: `http://apm-server:8200` (or `localhost:8200` locally)
  - Protocol: `http/protobuf`
  - Sampler: `always_on` (100% sampling)
- **Global Registration**: Registers OpenTelemetry instance globally for Micrometer Tracing

#### 2. **WebClientConfig** (Order Service)
- **Trace Context Filter**: Propagates trace context in outgoing HTTP requests
- **Mechanism**: 
  - Extracts OpenTelemetry context from current thread
  - Injects W3C `traceparent` header using TextMapPropagator
  - Works with Reactor's context propagation

#### 3. **APM Server**
- **OTLP Endpoints**:
  - HTTP: Port 4318 (`/v1/traces`)
  - gRPC: Port 4317
- **Processing**: Receives traces, validates, and forwards to Elasticsearch
- **Integration**: Connected to Kibana for trace visualization

#### 4. **Elasticsearch APM Indices**
- **Index Pattern**: `traces-apm-*`
- **Data**: Distributed traces with spans, service names, durations, errors

---

## Correlation ID Propagation

### Request Flow with Correlation ID

```mermaid
sequenceDiagram
    participant Client
    participant OrderService
    participant UserService
    participant MDC
    participant Logs
    
    Client->>OrderService: GET /orders<br/>X-Correlation-ID: abc-123
    
    Note over OrderService: CorrelationIdFilter.doFilterInternal()
    OrderService->>MDC: put("correlationId", "abc-123")
    OrderService->>OrderService: RequestLoggingInterceptor<br/>logs with correlationId
    
    OrderService->>UserService: GET /users/{id}<br/>X-Correlation-ID: abc-123<br/>traceparent: 00-...
    
    Note over UserService: CorrelationIdFilter extracts<br/>correlation ID from header
    UserService->>MDC: put("correlationId", "abc-123")
    UserService->>UserService: RequestLoggingInterceptor<br/>logs with correlationId
    
    UserService-->>OrderService: Response<br/>X-Correlation-ID: abc-123
    
    OrderService->>Logs: Log with correlationId: abc-123
    UserService->>Logs: Log with correlationId: abc-123
    
    OrderService-->>Client: Response<br/>X-Correlation-ID: abc-123
    
    Note over OrderService,UserService: MDC cleared after request
```

### Correlation ID in Logs

The correlation ID flows through the system as follows:

1. **Client Request**: Includes `X-Correlation-ID` header (or service generates one)
2. **Filter Extraction**: `CorrelationIdFilter` extracts from header or generates UUID
3. **MDC Storage**: Correlation ID stored in SLF4J MDC
4. **Logging**: All log statements automatically include correlation ID via LogstashEncoder
5. **Service-to-Service**: `WebClientConfig.correlationIdFilter()` propagates correlation ID in headers
6. **Logstash**: Extracts correlation ID from log JSON and indexes it
7. **Kibana**: Can filter/search logs by correlation ID to trace request across services

---

## Component Details

### 1. Elasticsearch

**Configuration** (`docker-compose.yml`):
- **Image**: `docker.elastic.co/elasticsearch/elasticsearch:8.11.0`
- **Ports**: 9200 (HTTP), 9300 (transport)
- **Security**: X-Pack security enabled
- **Memory**: 512MB heap
- **Health Check**: Checks cluster health via REST API

**Indices Created**:
- `app-logs-user-service-YYYY.MM.dd`: Daily log indices for user service
- `app-logs-order-service-YYYY.MM.dd`: Daily log indices for order service
- `traces-apm-*`: APM trace indices (managed by APM Server)

### 2. Logstash

**Configuration** (`logstash.conf`):
- **Inputs**:
  - TCP port 5000: Primary input for application logs (JSON lines)
  - Beats port 5044: For Filebeat (if used)
  - HTTP port 8080: Alternative HTTP input
  - UDP port 5001: Syslog-style logs
- **Filters**:
  - Correlation ID extraction from MDC or headers
  - Trace context extraction from W3C traceparent header
  - Service name normalization
  - Environment tagging
- **Output**: Elasticsearch with daily index rotation

**Performance**:
- Async appender in Logback reduces blocking
- Queue size: 512 logs
- Reconnection delay: 10 seconds
- Connection timeout: 5 seconds

### 3. Kibana

**Configuration**:
- **Port**: 5601
- **Elasticsearch Connection**: `http://elasticsearch:9200`
- **Security**: X-Pack security enabled
- **Features**:
  - Log visualization and search
  - Trace analysis
  - Dashboard creation
  - Index pattern management

### 4. APM Server

**Configuration** (`apm-server.yml`):
- **Host**: `0.0.0.0:8200` (API endpoint)
- **OTLP**:
  - gRPC: Port 4317
  - HTTP: Port 4318
- **Elasticsearch Output**: `http://elasticsearch:9200`
- **Kibana Integration**: Enabled for trace visualization
- **Data Streams**: Enabled (modern Elasticsearch data streams)

**Trace Collection**:
- Receives OTLP traces from OpenTelemetry SDK
- Validates and processes traces
- Stores in Elasticsearch APM indices
- Provides trace data to Kibana APM UI

---

## Configuration Summary

### Application Properties

#### User Service (`application.properties`)
```properties
# Logging
logging.logstash.host=localhost
logging.logstash.port=5000

# OpenTelemetry
otel.service.name=user-service
otel.exporter.otlp.endpoint=http://localhost:8200
otel.exporter.otlp.protocol=http/protobuf
otel.traces.sampler=always_on

# Correlation ID
correlation.id.header=X-Correlation-ID
```

#### Order Service (`application.properties`)
```properties
# Logging
logging.logstash.host=localhost
logging.logstash.port=5000

# OpenTelemetry
otel.service.name=order-service
otel.exporter.otlp.endpoint=http://localhost:8200
otel.exporter.otlp.protocol=http/protobuf
otel.traces.sampler=always_on

# Correlation ID
correlation.id.header=X-Correlation-ID
```

### Docker Compose Environment Variables

```yaml
ELASTIC_PASSWORD: changeme (default)
KIBANA_SYSTEM_PASSWORD: changeme (default)
ENCRYPTION_KEY: changeme-32-char-encryption-key (default)
```

### Logback Configuration

Both services use identical `logback-spring.xml`:
- **Console Appender**: JSON encoded logs to stdout
- **Logstash TCP Appender**: Sends to Logstash on port 5000
- **MDC Fields**: `correlationId`, `traceId`, `spanId`
- **Custom Fields**: `service`, `environment`

### Filter and Interceptor Registration

#### User Service
- **CorrelationIdFilter**: Registered in `SecurityConfig` (before security filters)
- **RequestLoggingInterceptor**: Registered in `WebMvcConfig`

#### Order Service
- **CorrelationIdFilter**: `@Component` with `@Order(1)` (auto-registered)
- **RequestLoggingInterceptor**: Registered in `WebMvcConfig`

---

## Key Features

### 1. **Centralized Logging**
- All microservice logs collected in one place
- JSON format for structured logging
- Daily index rotation for log retention management
- Service-specific indices for easy filtering

### 2. **Distributed Tracing**
- OpenTelemetry standard for vendor-agnostic tracing
- Automatic instrumentation via Micrometer Tracing
- Manual trace context propagation in WebClient
- Full request flow visibility across services

### 3. **Request Correlation**
- Correlation IDs track requests across service boundaries
- Automatic propagation via HTTP headers
- Included in all log entries via MDC
- Enables end-to-end request tracing in Kibana

### 4. **Observability**
- Kibana dashboards for log analysis
- APM UI for trace visualization
- Service maps showing service dependencies
- Performance metrics and error tracking

