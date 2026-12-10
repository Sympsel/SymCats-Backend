-- Destructive reset script. Stop the backend before executing it.
SET FOREIGN_KEY_CHECKS = 0;
DROP DATABASE IF EXISTS `pet_adoption`;
SET FOREIGN_KEY_CHECKS = 1;
