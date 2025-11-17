# Kibana Configuration

This directory contains Kibana configuration files for the ELK stack integration.

## Index Patterns

The `index-patterns.json` file defines index patterns for:
- `app-logs-*-*`: Application logs from all services (changed from logs-*-* to avoid conflict with built-in template)
- `traces-*-*`: Distributed tracing data

## Dashboard Setup

After deploying the ELK stack, import the following dashboards in Kibana:

### 1. Request Journey Dashboard
- Visualizes request flow across microservices
- Filters by correlation ID to track a single request
- Shows service interactions and timing

### 2. Service Health Dashboard
- Service-level metrics and health status
- Error rates and response times
- Request volume per service

### 3. Error Analysis Dashboard
- Error logs grouped by service and error type
- Error trends over time
- Correlation IDs for failed requests

### 4. Performance Dashboard
- Response time percentiles
- Request duration analysis
- Service performance comparison

## Manual Setup Steps

1. Access Kibana at `http://localhost:5601`
2. Go to Stack Management > Index Patterns
3. Create index patterns:
   - `app-logs-*-*` with time field `@timestamp`
   - `traces-*-*` with time field `@timestamp` (if using tracing)
4. Create saved searches for common queries
5. Build dashboards using the saved searches

## Saved Searches

### Find Request by Correlation ID
```
correlationId: "YOUR_CORRELATION_ID"
```

### Find All Logs for a Trace
```
traceId: "YOUR_TRACE_ID"
```

### Find Errors in Last Hour
```
level: "ERROR" AND @timestamp:[now-1h TO now]
```

### Find Slow Requests
```
httpDuration:>1000
```

