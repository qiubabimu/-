package com.xingtu.workshop.security;

import com.xingtu.workshop.entity.Worker;
import com.xingtu.workshop.mapper.WorkerMapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class UserDetailsServiceImpl implements UserDetailsService {

    private final WorkerMapper workerMapper;

    @Override
    public UserDetails loadUserByUsername(String workNo) throws UsernameNotFoundException {
        Worker worker = workerMapper.selectOne(new LambdaQueryWrapper<Worker>().eq(Worker::getWorkNo, workNo));
        if (worker == null) {
            throw new UsernameNotFoundException("工号不存在");
        }
        return new LoginUser(
                worker.getId(),
                worker.getWorkNo(),
                worker.getName(),
                worker.getPassword(),
                worker.getIsAdmin() != null && worker.getIsAdmin() == 1,
                worker.getStatus() != null && worker.getStatus() == 1
        );
    }
}
