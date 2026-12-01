package com.knowbot.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.knowbot.entities.User;

public interface UserRepository extends JpaRepository<User,Long>
{
    
}
