#!/usr/bin/env bash
status=0
# PayTabs Infrastructure Health Check

echo "================================="
echo "PayTabs Server Health Check"
echo "Time: $(date)"
echo "================================="


#Check Nginx service status
if systemctl is-active --quiet nginx; then
    echo "[OK] Nginx is running"
else
    echo "[ERROR] Nginx is not running"
    status=1
fi


# Check website HTTP response
http_code=$(curl -s -o /dev/null -w "%{http_code}" http://localhost)

if [ "$http_code" = "200" ]; then
    echo "[OK] Website returned HTTP 200"
else
    echo "[ERROR] Website returned HTTP $http_code"
    status=1
fi


# Check CPU usage
cpu_usage=$(top -bn1 | awk '/^%Cpu/ {print int(100 - $8)}')

echo "CPU Usage: ${cpu_usage}%"

if [ "$cpu_usage" -ge 80 ]; then
    echo "[WARNING] High CPU usage"
else
    echo "[OK] CPU usage is normal"
fi

# Check RAM usage
memory_usage=$(free | awk '/Mem:/ {print int(($2-$7)/$2*100)}')

echo "Memory Usage: ${memory_usage}%"

if [ "$memory_usage" -ge 80 ]; then
    echo "[WARNING] High memory usage"
else
    echo "[OK] Memory usage is normal"
fi

# Check disk usage
disk_usage=$(df -P / | awk 'NR==2 {gsub("%","",$5); print $5}')

echo "Disk Usage: ${disk_usage}%"

if [ "$disk_usage" -ge 85 ]; then
    echo "[WARNING] High disk usage"
else
    echo "[OK] Disk usage is normal"
fi


# Hostname and uptime
echo "Hostname: $(hostname)"
echo "Uptime: $(uptime -p)"

# Top 5 memory-consuming processes
echo ""
echo "Top 5 Memory Consuming Processes:"
ps -eo pid,comm,%mem --sort=-%mem | head -n 6

exit "$status"
