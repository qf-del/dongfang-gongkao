package com.dongfang.gongkao.mapper;

import com.dongfang.gongkao.entity.PkPlayer;
import com.dongfang.gongkao.entity.PkRoom;
import org.apache.ibatis.annotations.*;

import java.util.List;

/**
 * 多人 PK 房间 Mapper
 */
@Mapper
public interface PkMapper {

    @Insert("""
            INSERT INTO pk_room(code, owner_id, question_ids, max_players, status)
            VALUES(#{code}, #{ownerId}, #{questionIds}, #{maxPlayers}, 'WAITING')
            """)
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insertRoom(PkRoom room);

    @Select("SELECT * FROM pk_room WHERE code = #{code} ORDER BY id DESC LIMIT 1")
    PkRoom findRoom(String code);

    @Update("UPDATE pk_room SET status = #{status} WHERE id = #{id}")
    int updateRoomStatus(@Param("id") Long id, @Param("status") String status);

    @Insert("INSERT INTO pk_player(room_id, user_id, name) VALUES(#{roomId}, #{userId}, #{name})")
    int addPlayer(@Param("roomId") Long roomId, @Param("userId") Long userId, @Param("name") String name);

    @Select("SELECT * FROM pk_player WHERE room_id = #{roomId} ORDER BY score DESC, q_idx DESC, id ASC")
    List<PkPlayer> players(Long roomId);

    @Select("SELECT * FROM pk_player WHERE room_id = #{roomId} AND user_id = #{userId} LIMIT 1")
    PkPlayer findPlayer(@Param("roomId") Long roomId, @Param("userId") Long userId);

    @Select("SELECT COUNT(*) FROM pk_player WHERE room_id = #{roomId}")
    int countPlayers(Long roomId);

    @Update("UPDATE pk_player SET score = #{score}, q_idx = #{qIdx}, finished = #{finished} WHERE id = #{id}")
    int updatePlayer(@Param("id") Long id, @Param("score") int score, @Param("qIdx") int qIdx, @Param("finished") int finished);

    /** 清理 1 天前的房间与参赛记录，避免表膨胀 */
    @Delete("DELETE p FROM pk_player p JOIN pk_room r ON r.id = p.room_id WHERE r.created_at < DATE_SUB(NOW(), INTERVAL 1 DAY)")
    int purgeOldPlayers();

    @Delete("DELETE FROM pk_room WHERE created_at < DATE_SUB(NOW(), INTERVAL 1 DAY)")
    int purgeOldRooms();
}
