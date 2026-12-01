export async function apiRequest(path, credentials, options = {}) {
  const encoded = btoa(
    `${credentials.username}:${credentials.password}`
  );

  const response = await fetch(path, {
    ...options,
    headers: {
      "Content-Type": "application/json",
      ...options.headers,
      Authorization: `Basic ${encoded}`
    }
  });

  if (!response.ok) {
    throw new Error(`Request failed: HTTP ${response.status}`);
  }

  return response.json();
}

export function submitTransaction(credentials, transaction) {
  return apiRequest("/transaction", credentials, {
    method: "POST",
    body: JSON.stringify(transaction),
  });
}