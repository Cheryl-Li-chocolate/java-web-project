package com.itheima.sevice.impl;

import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import com.itheima.mapper.EmpExprMapper;
import com.itheima.mapper.EmpLogMapper;
import com.itheima.mapper.EmpMapper;
import com.itheima.pojo.*;
import com.itheima.sevice.EmpService;
import com.itheima.utils.JwtUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;

@Slf4j
@Service
public class EmpServiceImpl implements EmpService {
    @Autowired
    private EmpMapper empMapper;
    @Autowired
    private EmpExprMapper empExprMapper;
    @Autowired
    private EmpLogMapper empLogMapper;
    @Autowired
    private com.itheima.service.EmpLogService empLogService;

    //    @Override
//    public PageResult<Emp> page(Integer page, Integer pageSize,
//                                String name,
//                                Integer gender,
//                                LocalDate begin,
//                                LocalDate end) {
//        PageHelper.startPage(page,pageSize);
//        List<Emp> empList = empMapper.list(name, gender, begin, end);
//        Page<Emp> p= (Page<Emp>) empList;
//        return new PageResult<Emp>(p.getTotal(),p.getResult());
//
//    }
@Override
public PageResult<Emp> page(EmpQueryParam empQueryParam) {
    PageHelper.startPage(empQueryParam.getPage(),empQueryParam.getPageSize());
    List<Emp> empList = empMapper.list(empQueryParam);
    Page<Emp> p= (Page<Emp>) empList;
    return new PageResult<Emp>(p.getTotal(),p.getResult());

}

@Transactional(rollbackFor = Exception.class)
@Override
    public void save(Emp emp) {
    try {
        emp.setCreateTime(LocalDateTime.now());
        emp.setUpdateTime(LocalDateTime.now());
        empMapper.insert(emp);
        List<EmpExpr> exprList = emp.getExprList();
        if(!CollectionUtils.isEmpty(exprList)){
            exprList.forEach(expr->expr.setEmpId(emp.getId()) );
            empExprMapper.insertBatch(exprList);
        }
    }finally{
        EmpLog empLog = new EmpLog(null, LocalDateTime.now(), "新增员工" + emp);
        empLogService.insertLog(empLog);
    }
    }
    @Transactional(rollbackFor = Exception.class)
    @Override
    public void delete(List<Integer> ids) {
    //1.删除员工的基本信息
        empMapper.deleteByIds(ids);
        // 2.删除员工的工作信息
        empExprMapper.deleteByEmpIds(ids);

    }
    @Override
    public Emp getInfo(Integer id) {
    return empMapper.getById(id);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void update(Emp emp) {
        emp.setUpdateTime(LocalDateTime.now());
        empMapper.updateById(emp);

        empExprMapper.deleteByEmpIds(Arrays.asList(emp.getId()));
        List <EmpExpr> exprList = emp.getExprList();
        if(!CollectionUtils.isEmpty(exprList)){
            exprList.forEach(expr->expr.setEmpId(emp.getId()) );
            empExprMapper.insertBatch(exprList);
        }
    }

    @Override
    public LoginInfo login(Emp emp) {
        Emp e= empMapper.selectByUsernameAndPassword(emp);
        if(e!=null){
            log.info("登录: {}", e);
            Map<String,Object> claims=new HashMap<>();
            claims.put("id", e.getId());
            claims.put("username", e.getUsername());
            String jwt=JwtUtils.generateToken(claims);
            return new LoginInfo(e.getId(),e.getUsername(),e.getName(),jwt);
        }
    return null;
    }
}
