
# PayTabs Infrastructure Troubleshooting Report

## Scenario: Website Inaccessible

**Date:** December 2, 2026
**Environment:** Ubuntu Linux running under WSL2
**Affected service:** Nginx
**Monitoring:** Node Exporter and Prometheus

## 1. Problem Description

The Nginx web server was deliberately stopped to simulate a website outage.

The objective was to investigate the service failure, detect it through monitoring, restore the website, and verify recovery.

## 2. Failure Simulation

Command used:

```bash
sudo systemctl stop nginx
```

The service entered the inactive state, making the website unavailable through Nginx.

## 3. Investigation

The following commands were used or identified for diagnosis:

### Check service status

```bash
systemctl is-active nginx
sudo systemctl status nginx --no-pager
```

### Check HTTP availability

```bash
curl --max-time 5 -I http://localhost
```

### Inspect listening ports

```bash
sudo ss -tulpn | grep ':80 '
```

### Examine service logs

```bash
sudo journalctl -u nginx -n 15 --no-pager
```

### Additional network diagnostics

```bash
ping -c 4 127.0.0.1
```

```bash
tracepath 127.0.0.1
```

These additional network commands are included as diagnostic references, not as evidence of commands executed during the test.

## 4. Monitoring and Alerting

Prometheus monitored the following Node Exporter metric:

```promql
node_systemd_unit_state{name="nginx.service",state="active"}
```

The alert rule triggered when the metric remained equal to zero for one minute.

**Alert name:** NginxServiceDown
**Severity:** Critical
**Observed alert state:** Firing

This confirmed that Prometheus detected the simulated service failure.

## 5. Root Cause

The Nginx systemd service had been intentionally stopped.

The issue was not caused by a DNS error, application bug, or network configuration change.

## 6. Resolution

The service was restored using:

```bash
sudo systemctl start nginx
```

## 7. Recovery Verification

The following results were observed:

- Nginx service status: `active`
- HTTP response: `200 OK`
- TCP port 80: Listening
- Prometheus alert state: `inactive`

The systemd journal recorded the service stopping at approximately 07:21 UTC and restarting at 07:28 UTC on December 2, 2026.

## 8. Lessons Learned

- Service monitoring helps detect failures without relying solely on manual website checks.
- `systemctl` and `journalctl` are useful for diagnosing service-level outages.
- `ss` verifies whether the expected network port is listening.
- `curl` confirms application availability.
- Prometheus alert rules can detect failures and verify recovery.

## 9. Limitations

This test was performed locally under WSL2, not on a publicly accessible production server.

The Prometheus alert was verified in its firing state, but external notifications through Alertmanager were not configured.
