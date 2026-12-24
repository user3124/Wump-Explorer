ALTER TABLE permissions
ADD CONSTRAINT fk_permissions_user
FOREIGN KEY (user_id) REFERENCES users(id);

ALTER TABLE permissions
ADD CONSTRAINT fk_permissions_resource
FOREIGN KEY (resource_id) REFERENCES resources(id);

CREATE INDEX idx_permissions_user ON permissions(user_id);
CREATE INDEX idx_permissions_resource ON permissions(resource_id);