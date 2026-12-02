
# PayTabs Technical Assessment — Infrastructure & DevOps

## Overview

This project demonstrates Linux server administration, security hardening, Nginx web hosting, infrastructure monitoring, service-failure detection, troubleshooting, automation, and Docker deployment.

**Environment:** Ubuntu 26.04.1 LTS on WSL2, Windows 11, Docker Desktop.

This is a local infrastructure demonstration, not a publicly deployed production server.

## Architecture

See [Infrastructure Architecture](docs/architecture.md) for the Mermaid architecture diagram and component descriptions.

## 1. Linux Server Setup and Security

Two Linux users were configured:

- `adminuser` — administrative account with sudo access and SSH public-key authentication.
- `appuser` — non-administrative application account.

### SSH Hardening

OpenSSH Server was installed and configured with:

- Root SSH login disabled.
- Public-key authentication enabled.
- SSH key-based login verified for `adminuser`.
- Root SSH login denial verified.

Configuration: [SSH Hardening](configs/ssh-hardening.conf)

### Password Policy

The following password-complexity settings were configured using PAM and `libpam-pwquality`:

- Minimum password length: 12
- Minimum character classes: 3
- Maximum consecutive repeated characters: 3
- Minimum difference from previous password: 4

Password aging was configured for `adminuser` and `appuser`:

- Maximum password age: 90 days
- Minimum password age: 1 day
- Expiry warning: 7 days

Configuration: [Password Policy](configs/password-policy.conf)

### Firewall

UFW rules were configured to allow:

- TCP 22 — SSH
- TCP 80 — HTTP
- TCP 443 — HTTPS

Default incoming policy was set to deny, and outgoing policy to allow.

**Limitation:** UFW remained inactive in this WSL2 demonstration. The rules are documented but were not enforced.

Configuration: [UFW Rules](configs/ufw-rules.txt)

## 2. Nginx Web Hosting

Nginx was installed as a systemd service and configured to host a sample PayTabs website.

- Website directory: `/var/www/paytabs`
- HTTP port: `80`
- Custom hostname: `paytabs.local`
- Access log: `/var/log/nginx/paytabs-access.log`
- Error log: `/var/log/nginx/paytabs-error.log`

Security improvements included hiding the Nginx version and adding:

- `X-Content-Type-Options: nosniff`
- `X-Frame-Options: DENY`
- `Referrer-Policy: strict-origin-when-cross-origin`

### Validation

```bash
sudo nginx -t
curl -I http://localhost
curl -I http://$(hostname -I | awk '{print $1}')
curl --noproxy '*' -I http://paytabs.local
```

The localhost and server-IP tests returned HTTP 200.

The custom hostname uses local hosts-file resolution and is not publicly registered.

Configuration: [Nginx Site](configs/nginx-paytabs.conf)

## 3. Infrastructure Monitoring

### Node Exporter

Prometheus Node Exporter was installed and enabled as a systemd service.

Metrics endpoint:

```text
http://localhost:9100/metrics
```

Monitored metrics include:

| Resource | Example Metric |
|---|---|
| CPU | `node_cpu_seconds_total` |
| Memory | `node_memory_MemAvailable_bytes` |
| Disk I/O | `node_disk_read_bytes_total` |
| Available disk space | `node_filesystem_avail_bytes` |
| Network traffic | `node_network_receive_bytes_total` |
| Uptime | `node_boot_time_seconds` |

Counter-based usage rates require calculations over time.

### Systemd Service Monitoring

Node Exporter exposed the active states of:

- `nginx.service`
- `ssh.service`
- `rsyslog.service`

All three services returned an active-state metric value of `1` during validation.

### Prometheus

Prometheus was installed and configured to scrape:

- Node Exporter: `localhost:9100`
- Prometheus: `localhost:9090`

Both targets reported `health: up` with no scrape errors.

Configuration: [Prometheus](configs/prometheus.yml)

### Alerting

A Prometheus alert rule named `NginxServiceDown` detects when Nginx remains inactive for one minute.

The rule was validated using `promtool`.

During a controlled Nginx outage:

1. Nginx was stopped.
2. Prometheus detected the service failure.
3. The alert entered the `firing` state.
4. Nginx was restarted.
5. The alert returned to `inactive`.

Configuration: [Alert Rules](configs/paytabs-alerts.yml)

**Limitation:** Prometheus alert evaluation was verified, but external notifications through Alertmanager were not configured.

## 4. Network and Service Troubleshooting

A controlled website outage was simulated by stopping Nginx.

Diagnostic tools included:

- `systemctl` — service status
- `ss` — listening ports
- `journalctl` — service logs
- `curl` — HTTP availability

The root cause was the intentionally stopped Nginx service.

Recovery was verified through an active service state, HTTP 200 response, and cleared Prometheus alert.

See [Troubleshooting Report](docs/troubleshooting.md) for the investigation and recovery evidence.

## 5. Health-Check Automation

The Bash script at [scripts/healthcheck.sh](scripts/healthcheck.sh) reports:

- Hostname
- System uptime
- CPU usage
- Memory usage
- Disk usage
- Five highest memory-consuming processes
- Nginx service status
- Website HTTP availability

Run it using:

```bash
bash scripts/healthcheck.sh
```

## 6. Docker Deployment

Docker Desktop was used to run an independent Nginx container.

### Run the Container

```bash
docker run -d --name nginx --restart unless-stopped -p 8080:80 nginx
```

### Validate the Deployment

```bash
docker ps
curl -I http://localhost:8080
docker logs --tail 20 nginx
docker inspect --format '{{.HostConfig.RestartPolicy.Name}}' nginx
docker images nginx
```

**Observed results:**

- Container status: Running
- Host-to-container port mapping: `8080:80`
- HTTP response: `200 OK`
- Restart policy: `unless-stopped`
- Nginx access and startup logs: Verified

### Docker Concepts

- **Image:** A packaged application and its dependencies.
- **Container:** An isolated running instance created from an image.
- **Port mapping:** `8080:80` forwards host port 8080 to container port 80.
- **Logs:** `docker logs` displays container output.
- **Restart policy:** `unless-stopped` restarts the container automatically unless it has been explicitly stopped.

## 7. Project Structure

```text
infra-devops/
├── configs/
│   ├── nginx-paytabs.conf
│   ├── password-policy.conf
│   ├── paytabs-alerts.yml
│   ├── prometheus.yml
│   ├── ssh-hardening.conf
│   └── ufw-rules.txt
├── docs/
│   ├── architecture.md
│   └── troubleshooting.md
├── scripts/
│   └── healthcheck.sh
└── README.md
```

## 8. Deployment Limitations

- Ubuntu runs under WSL2 rather than on a dedicated public server.
- UFW rules are configured but the firewall remains inactive.
- HTTPS port 443 is permitted in the documented rules, but TLS hosting was not configured.
- `paytabs.local` is a local hostname, not a public DNS record.
- Prometheus alert rules were tested, but no external alert notification receiver was configured.
- The Docker deployment uses the official Nginx image and serves its default website.

## Conclusion

The assessment demonstrates Linux administration, SSH hardening, Nginx hosting, infrastructure metrics collection, Prometheus alert evaluation, troubleshooting, Bash automation, and container deployment in a local WSL2 environment.

## Evidence & Verification

The following screenshots demonstrate the infrastructure configuration, deployment, monitoring, and testing performed for this assessment.

| # | Evidence | Screenshot |
|---|---|---|
| 1 | Nginx service running | [View](evidence/01-nginx-running.png) |
| 2 | Successful HTTP response from Nginx | [View](evidence/02-nginx-http-response.png) |
| 3 | SSH hardening and key-based authentication | [View](evidence/03-ssh-hardening.png) |
| 4 | Configured UFW firewall rules (inactive in WSL2) | [View](evidence/04-firewall-rules.png) |
| 5 | Prometheus monitoring targets | [View](evidence/05-prometheus-targets.png) |
| 6 | Nginx failure alert firing | [View](evidence/06-nginx-alert.png) |
| 7 | System health monitoring script output | [View](evidence/07-healthcheck-output.png) |
| 8 | Docker Nginx deployment and HTTP response | [View](evidence/08-docker-container.png) |

**Environment note:** Testing was performed using Ubuntu 26.04.1 under WSL2 and Docker Desktop. UFW rules were configured but not activated in WSL2; active firewall enforcement was not demonstrated.
