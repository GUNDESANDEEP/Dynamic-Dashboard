package com.axlero.dashboardbuilder.repositories;

import com.axlero.dashboardbuilder.entities.Workspace;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface WorkspaceRepository extends JpaRepository<Workspace, Long> {

    List<Workspace> findByOwnerId(Long ownerId);

    @Query("SELECT w FROM Workspace w WHERE w.owner.id = :userId OR :userId IN (SELECT m.id FROM w.members m)")
    List<Workspace> findAllAccessibleByUserId(@Param("userId") Long userId);
}
