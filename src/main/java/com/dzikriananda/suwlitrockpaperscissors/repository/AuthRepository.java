package com.dzikriananda.suwlitrockpaperscissors.repository;

import com.dzikriananda.suwlitrockpaperscissors.model.database_model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

public interface AuthRepository extends JpaRepository<User, Integer> {


    @Query(value = "SELECT * FROM users", nativeQuery = true)
    List<User> findAllUser();

    @Transactional
    @Query(value = "INSERT INTO users(email, username, password,user_id) " +
            "VALUES (:email, :username, :password, :user_id) RETURNING id", nativeQuery = true)
    int saveUser(
            @Param("email") String email,
            @Param("username") String username,
            @Param("password") String password,
            @Param("user_id") String userId
    );

    @Query(value = "SELECT * FROM Users WHERE email = :email", nativeQuery = true)
    List<User> findUserByEmail(@Param("email") String email);

    @Query(value = "SELECT user_id FROM Users WHERE user_id = :user_id", nativeQuery = true)
    List<Object[]> findUserId(@Param("user_id") String userId);

    @Query(value = "SELECT user_id FROM Users WHERE email = :email", nativeQuery = true)
    List<Object> findUserIdByEmail(@Param("email") String email);



    @Query(value = "SELECT username FROM Users WHERE user_id = :user_id", nativeQuery = true)
    List<Object> findUsername(@Param("user_id") String userId);


}