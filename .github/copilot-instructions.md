# Code Review Conventions — spring-aist-epam

Stack: Java 17, Spring Boot 2.6.15, layered (Controller → Service → Repository → Entity), root com.codekitchen.

## Flag
- Null/Optional misuse on service returns
- Missing @Transactional on write paths
- State-changing forms without CSRF token
- Plain-text credentials or hardcoded secrets
- Password handling without BCrypt

## Do not flag
- Getter/setter boilerplate
- Test class structure
- Existing Javadoc style

## Governance
Review comments are suggestions. Developer approves before merge.
