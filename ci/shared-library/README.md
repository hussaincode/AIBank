# Jenkins Shared Library (Template)

This folder is a template for your Jenkins Shared Library. Create a separate repo and move these files there.

## Steps
1. Create a new repo `bank-shared-lib`.
2. Copy `ci/shared-library/vars` into that repo.
3. Register the shared library in Jenkins (Manage Jenkins -> Configure System -> Global Pipeline Libraries).
4. Name it `bank-shared-lib` and set it to load `main`.
