package com.ledger.service;

import com.ledger.dto.LoginDTO;
import com.ledger.dto.RegisterDTO;
import com.ledger.vo.LoginVO;
import com.ledger.vo.UserVO;

public interface AuthService {

    LoginVO login(LoginDTO dto);

    UserVO register(RegisterDTO dto);

    UserVO currentUser();
}
