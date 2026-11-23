package com.xingtu.workshop.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.xingtu.workshop.common.BusinessException;
import com.xingtu.workshop.common.PageResult;
import com.xingtu.workshop.dto.WorkerRequest;
import com.xingtu.workshop.entity.Worker;
import com.xingtu.workshop.entity.WorkerProcess;
import com.xingtu.workshop.entity.WorkRecord;
import com.xingtu.workshop.mapper.WorkerMapper;
import com.xingtu.workshop.mapper.WorkerProcessMapper;
import com.xingtu.workshop.mapper.WorkRecordMapper;
import com.xingtu.workshop.security.SecurityUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

@Service
@RequiredArgsConstructor
public class WorkerService {

    private final WorkerMapper workerMapper;
    private final WorkerProcessMapper workerProcessMapper;
    private final WorkRecordMapper workRecordMapper;
    private final PasswordEncoder passwordEncoder;

    public PageResult<Worker> page(long page, long size, String keyword) {
        SecurityUtils.requireAdmin();
        LambdaQueryWrapper<Worker> qw = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(keyword)) {
            qw.and(w -> w.like(Worker::getWorkNo, keyword).or().like(Worker::getName, keyword));
        }
        qw.orderByDesc(Worker::getId);
        Page<Worker> result = workerMapper.selectPage(new Page<>(page, size), qw);
        result.getRecords().forEach(w -> w.setPassword(null));
        return PageResult.of(result.getTotal(), page, size, result.getRecords());
    }

    public Worker create(WorkerRequest req) {
        SecurityUtils.requireAdmin();
        Long count = workerMapper.selectCount(new LambdaQueryWrapper<Worker>().eq(Worker::getWorkNo, req.getWorkNo()));
        if (count > 0) {
            throw new BusinessException("工号已存在");
        }
        Worker worker = new Worker();
        worker.setWorkNo(req.getWorkNo());
        worker.setName(req.getName());
        worker.setPhone(req.getPhone());
        worker.setIsAdmin(req.getIsAdmin() == null ? 0 : req.getIsAdmin());
        worker.setStatus(req.getStatus() == null ? 1 : req.getStatus());
        worker.setFirstLogin(1);
        String raw = StringUtils.hasText(req.getPassword()) ? req.getPassword() : "worker123";
        worker.setPassword(passwordEncoder.encode(raw));
        workerMapper.insert(worker);
        worker.setPassword(null);
        return worker;
    }

    public Worker update(Integer id, WorkerRequest req) {
        SecurityUtils.requireAdmin();
        Worker worker = workerMapper.selectById(id);
        if (worker == null) {
            throw new BusinessException("工人不存在");
        }
        if (!worker.getWorkNo().equals(req.getWorkNo())) {
            Long count = workerMapper.selectCount(new LambdaQueryWrapper<Worker>().eq(Worker::getWorkNo, req.getWorkNo()));
            if (count > 0) {
                throw new BusinessException("工号已存在");
            }
        }
        worker.setWorkNo(req.getWorkNo());
        worker.setName(req.getName());
        worker.setPhone(req.getPhone());
        if (req.getIsAdmin() != null) {
            worker.setIsAdmin(req.getIsAdmin());
        }
        if (req.getStatus() != null) {
            worker.setStatus(req.getStatus());
        }
        workerMapper.updateById(worker);
        worker.setPassword(null);
        return worker;
    }

    public void resetPassword(Integer id) {
        SecurityUtils.requireAdmin();
        Worker worker = workerMapper.selectById(id);
        if (worker == null) {
            throw new BusinessException("工人不存在");
        }
        worker.setPassword(passwordEncoder.encode("worker123"));
        worker.setFirstLogin(1);
        workerMapper.updateById(worker);
    }

    public Worker profile() {
        Worker worker = workerMapper.selectById(SecurityUtils.currentWorkerId());
        if (worker != null) {
            worker.setPassword(null);
        }
        return worker;
    }

    /**
     * 删除工人：有报工记录则停用（离职），否则物理删除。
     */
    public void delete(Integer id) {
        SecurityUtils.requireAdmin();
        if (id.equals(SecurityUtils.currentWorkerId())) {
            throw new BusinessException("不能删除当前登录账号");
        }
        Worker worker = workerMapper.selectById(id);
        if (worker == null) {
            throw new BusinessException("工人不存在");
        }
        Long recordCount = workRecordMapper.selectCount(
                new LambdaQueryWrapper<WorkRecord>().eq(WorkRecord::getWorkerId, id));
        if (recordCount != null && recordCount > 0) {
            worker.setStatus(0);
            workerMapper.updateById(worker);
            return;
        }
        workerProcessMapper.delete(new LambdaQueryWrapper<WorkerProcess>()
                .eq(WorkerProcess::getWorkerId, id));
        workerMapper.deleteById(id);
    }
}
