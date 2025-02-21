#!/bin/bash

# Configuration – adjust these values to match your environment.
KEYCLOAK_URL="http://localhost:8089"      # Base URL for Keycloak
REALM="hackathon"                         # Replace with your realm name
ADMIN_USER="admin"                        # Keycloak admin username
ADMIN_PASSWORD="admin"                    # Keycloak admin password
CLIENT_ID="admin-cli"                     # Usually "admin-cli" for admin operations

# Define the users to create with roles. For admin-all, separate roles with a comma.
declare -A USERS=(
  ["admin-cto"]="CTO"
  ["admin-hr"]="HR"
  ["admin-all"]="CTO,HR"
)

# Default password and email domain
DEFAULT_PASSWORD="admin"
DEFAULT_EMAIL_DOMAIN="example.com"

echo "Requesting admin access token..."
TOKEN_RESPONSE=$(curl -s -X POST "${KEYCLOAK_URL}/realms/master/protocol/openid-connect/token" \
  -H "Content-Type: application/x-www-form-urlencoded" \
  -d "username=${ADMIN_USER}" \
  -d "password=${ADMIN_PASSWORD}" \
  -d "grant_type=password" \
  -d "client_id=${CLIENT_ID}")

ACCESS_TOKEN=$(echo "${TOKEN_RESPONSE}" | jq -r '.access_token')

if [ -z "${ACCESS_TOKEN}" ] || [ "${ACCESS_TOKEN}" = "null" ]; then
  echo "Failed to obtain access token."
  exit 1
fi

echo "Access token obtained."

# Iterate over each user and assign roles.
for USERNAME in "${!USERS[@]}"; do
  ROLE_STRING="${USERS[$USERNAME]}"

  # Split ROLE_STRING by comma to handle multiple roles for admin-all.
  IFS=',' read -r -a ROLE_ARRAY <<< "$ROLE_STRING"

  EMAIL="${USERNAME}@${DEFAULT_EMAIL_DOMAIN}"
  echo "Creating user ${USERNAME} with roles: ${ROLE_ARRAY[*]}..."

  USER_JSON=$(cat <<EOF
{
  "username": "${USERNAME}",
  "enabled": true,
  "firstName": "${USERNAME}",
  "lastName": "",
  "email": "${EMAIL}",
  "credentials": [
    {
      "type": "password",
      "value": "${DEFAULT_PASSWORD}",
      "temporary": false
    }
  ]
}
EOF
  )

  CREATE_RESPONSE=$(curl -s -w "\n%{http_code}" -X POST "${KEYCLOAK_URL}/admin/realms/${REALM}/users" \
    -H "Content-Type: application/json" \
    -H "Authorization: Bearer ${ACCESS_TOKEN}" \
    -d "${USER_JSON}")

  HTTP_CODE=$(echo "${CREATE_RESPONSE}" | tail -n1)
  if [ "${HTTP_CODE}" != "201" ]; then
    echo "Failed to create user ${USERNAME}. HTTP code: ${HTTP_CODE}"
    echo "Response: ${CREATE_RESPONSE}"
    continue
  fi

  echo "User ${USERNAME} created successfully."

  # Retrieve the user ID by searching with the username.
  echo "Retrieving user ID for ${USERNAME}..."
  USER_ID=$(curl -s -X GET "${KEYCLOAK_URL}/admin/realms/${REALM}/users?username=${USERNAME}" \
    -H "Authorization: Bearer ${ACCESS_TOKEN}" | jq -r '.[0].id')

  if [ -z "${USER_ID}" ] || [ "${USER_ID}" = "null" ]; then
    echo "Failed to retrieve user ID for ${USERNAME}."
    continue
  fi

  echo "User ID for ${USERNAME} is ${USER_ID}."

  # Retrieve all realm roles.
  ALL_ROLES=$(curl -s -X GET "${KEYCLOAK_URL}/admin/realms/${REALM}/roles" \
    -H "Authorization: Bearer ${ACCESS_TOKEN}")

  # Build a JSON array for the roles to assign.
  ROLE_JSON_ARRAY="["
  for ROLE in "${ROLE_ARRAY[@]}"; do
    ROLE_OBJ=$(echo "${ALL_ROLES}" | jq -c --arg role "${ROLE}" 'map(select(.name == $role)) | .[0]')
    if [ "${ROLE_OBJ}" = "null" ]; then
      echo "Role '${ROLE}' not found in realm '${REALM}'."
      continue
    fi
    ROLE_JSON_ARRAY+="${ROLE_OBJ},"
  done
  # Remove trailing comma and close the JSON array.
  ROLE_JSON_ARRAY=$(echo "${ROLE_JSON_ARRAY}" | sed 's/,$//')
  ROLE_JSON_ARRAY="${ROLE_JSON_ARRAY}]"

  echo "Assigning roles ${ROLE_JSON_ARRAY} to user ${USERNAME}..."
  ASSIGN_RESPONSE=$(curl -s -w "\n%{http_code}" -X POST "${KEYCLOAK_URL}/admin/realms/${REALM}/users/${USER_ID}/role-mappings/realm" \
    -H "Content-Type: application/json" \
    -H "Authorization: Bearer ${ACCESS_TOKEN}" \
    -d "${ROLE_JSON_ARRAY}")

  HTTP_CODE_ROLE=$(echo "${ASSIGN_RESPONSE}" | tail -n1)
  if [ "${HTTP_CODE_ROLE}" != "204" ]; then
    echo "Failed to assign roles to user ${USERNAME}. HTTP code: ${HTTP_CODE_ROLE}"
    echo "Response: ${ASSIGN_RESPONSE}"
    continue
  fi

  echo "Roles assigned successfully to user ${USERNAME}."
done

echo "All operations completed."
