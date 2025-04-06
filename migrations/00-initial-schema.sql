CREATE TABLE chats (
                       id BIGINT PRIMARY KEY,
                       name VARCHAR(255)
);

CREATE TABLE links (
                       id BIGINT PRIMARY KEY,
                       url VARCHAR(255) NOT NULL,
                       last_updated TIMESTAMP
);

CREATE TABLE chat_links (
                            chat_id BIGINT REFERENCES chats(id),
                            link_id BIGINT REFERENCES links(id),
                            PRIMARY KEY (chat_id, link_id)
);

CREATE TABLE tags (
                      id BIGSERIAL PRIMARY KEY,
                      name VARCHAR(255) NOT NULL UNIQUE
);

CREATE TABLE filters (
                         id BIGSERIAL PRIMARY KEY,
                         name VARCHAR(255) NOT NULL UNIQUE
);

CREATE TABLE link_tags (
                           link_id BIGINT NOT NULL,
                           tag_id BIGINT NOT NULL,
                           PRIMARY KEY (link_id, tag_id),
                           FOREIGN KEY (link_id) REFERENCES links(id) ON DELETE CASCADE,
                           FOREIGN KEY (tag_id) REFERENCES tags(id) ON DELETE CASCADE
);

CREATE TABLE link_filters (
                              link_id BIGINT NOT NULL,
                              filter_id BIGINT NOT NULL,
                              PRIMARY KEY (link_id, filter_id),
                              FOREIGN KEY (link_id) REFERENCES links(id) ON DELETE CASCADE,
                              FOREIGN KEY (filter_id) REFERENCES filters(id) ON DELETE CASCADE
);

CREATE INDEX idx_links_last_updated ON links(last_updated);
CREATE INDEX idx_chat_links_chat_id ON chat_links(chat_id);
