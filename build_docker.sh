#!/bin/bash
NAMESPACE="${1:-codebase_b1779_app}"
docker build -t "$NAMESPACE" .