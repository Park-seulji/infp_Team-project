package com.yse.dev.member.Entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name="member")
@Getter
@Setter
@NoArgsConstructor
public class Member {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)	// MySQL의 AUTO_INCREMENT와 연동 (번호 자동 1씩 증가)
	private Long id;	// 회원 고유 일련변호 (1, 2, 3, ...)
	
	@Column
	private String username;
	
	@Column
	private String password;
	
	@Column
	private String nickname;
}
