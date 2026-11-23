package com.xingtu.workshop.config;

import com.xingtu.workshop.entity.Part;
import com.xingtu.workshop.entity.PartProcess;
import com.xingtu.workshop.entity.ProcessDict;
import com.xingtu.workshop.entity.Worker;
import com.xingtu.workshop.entity.WorkerProcess;
import com.xingtu.workshop.mapper.PartMapper;
import com.xingtu.workshop.mapper.PartProcessMapper;
import com.xingtu.workshop.mapper.ProcessDictMapper;
import com.xingtu.workshop.mapper.WorkerMapper;
import com.xingtu.workshop.mapper.WorkerProcessMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Slf4j
@Component
@RequiredArgsConstructor
public class DataInitializer implements ApplicationRunner {

    private final WorkerMapper workerMapper;
    private final PartMapper partMapper;
    private final ProcessDictMapper processDictMapper;
    private final PartProcessMapper partProcessMapper;
    private final WorkerProcessMapper workerProcessMapper;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(ApplicationArguments args) {
        if (workerMapper.selectCount(null) > 0) {
            return;
        }
        log.info("初始化默认数据...");

        Worker admin = createWorker("admin", "管理员", "admin123", 1);
        Worker w1 = createWorker("W001", "张三", "worker123", 0);
        Worker w2 = createWorker("W002", "李四", "worker123", 0);
        Worker w3 = createWorker("W003", "王五", "worker123", 0);

        ProcessDict p1 = createProcess("P001", "下料", "0.5000");
        ProcessDict p2 = createProcess("P002", "粗车", "1.2000");
        ProcessDict p3 = createProcess("P003", "精车", "1.8000");
        ProcessDict p4 = createProcess("P004", "钻孔", "0.8000");
        ProcessDict p5 = createProcess("P005", "检验", "0.3000");

        Part part = new Part();
        part.setPartCode("PART-001");
        part.setPartName("示例轴承座");
        part.setStatus(1);
        partMapper.insert(part);

        bind(part.getId(), p1.getId(), 1);
        bind(part.getId(), p2.getId(), 2);
        bind(part.getId(), p3.getId(), 3);
        bind(part.getId(), p4.getId(), 4);
        bind(part.getId(), p5.getId(), 5);

        auth(w1.getId(), p1.getId(), p2.getId());
        auth(w2.getId(), p3.getId(), p4.getId());
        auth(w3.getId(), p5.getId());

        log.info("默认数据初始化完成：管理员 admin/admin123，工人 W001~W003/worker123");
    }

    private Worker createWorker(String workNo, String name, String password, int isAdmin) {
        Worker w = new Worker();
        w.setWorkNo(workNo);
        w.setName(name);
        w.setPassword(passwordEncoder.encode(password));
        w.setIsAdmin(isAdmin);
        w.setFirstLogin(isAdmin == 1 ? 0 : 1);
        w.setStatus(1);
        workerMapper.insert(w);
        return w;
    }

    private ProcessDict createProcess(String code, String name, String price) {
        ProcessDict p = new ProcessDict();
        p.setProcessCode(code);
        p.setProcessName(name);
        p.setUnitPrice(new BigDecimal(price));
        p.setStatus(1);
        processDictMapper.insert(p);
        return p;
    }

    private void bind(Integer partId, Integer processId, int sort) {
        PartProcess pp = new PartProcess();
        pp.setPartId(partId);
        pp.setProcessId(processId);
        pp.setSortOrder(sort);
        pp.setStatus(1);
        partProcessMapper.insert(pp);
    }

    private void auth(Integer workerId, Integer... processIds) {
        for (Integer pid : processIds) {
            WorkerProcess wp = new WorkerProcess();
            wp.setWorkerId(workerId);
            wp.setProcessId(pid);
            wp.setStatus(1);
            workerProcessMapper.insert(wp);
        }
    }
}
