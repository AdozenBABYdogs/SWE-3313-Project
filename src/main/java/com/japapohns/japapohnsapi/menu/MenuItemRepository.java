package com.japapohns.japapohnsapi.menu;

import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Access menu items in database.
 */
public interface MenuItemRepository extends JpaRepository<MenuItemEntity, Long> {
}