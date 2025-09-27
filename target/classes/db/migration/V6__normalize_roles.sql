-- Normalize user roles: JEFE_OPERACIONES -> JEFE (idempotent)
UPDATE usuarios 
SET rol = 'JEFE' 
WHERE rol IN ('JEFE_OPERACIONES', 'jefe_operaciones') 
  AND rol != 'JEFE';

-- Ensure role values are standardized (idempotent constraint)
-- This will help catch any inconsistent role values in the future
-- Note: Constraint will be enforced by JPA enum mapping