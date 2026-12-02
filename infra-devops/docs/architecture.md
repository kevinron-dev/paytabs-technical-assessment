
# PayTabs Infrastructure Architecture

```mermaid
flowchart TD
    A[Users / Browser] --> B[Nginx Web Server]
    B --> C[Ubuntu Linux - WSL2]
    C --> D[Node Exporter :9100]
    E[Prometheus :9090] -->|Scrapes metrics| D
    E --> F[Service Failure Alert Rules]

    G[Docker Desktop] --> H[Nginx Container :8080]
```

## Components

- **Nginx:** Hosts the PayTabs sample website on port 80.
- **Ubuntu Linux:** Provides the server environment, SSH, systemd, and logging.
- **Node Exporter:** Exposes CPU, memory, disk, network, uptime, and systemd metrics.
- **Prometheus:** Scrapes Node Exporter and evaluates alerting rules.
- **Docker:** Runs an independent Nginx container on host port 8080.

## Environment

This project uses Ubuntu under WSL2 and Docker Desktop for local infrastructure demonstration. It is not a publicly deployed production server.
