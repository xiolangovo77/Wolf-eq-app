package com.ecnu.controller.admin;

import com.ecnu.model.dto.MomentDTO;
import com.ecnu.model.entity.Moment;
import com.ecnu.result.Result;
import com.ecnu.service.MomentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/admin/moment")
@Slf4j
@Tag(name = "管理端朋友圈文案接口")
public class MomentController {

    @Resource
    private MomentService momentService;

    @GetMapping("/list")
    @Operation(summary = "查询朋友圈文案列表")
    public Result<List<Moment>> list() {
        log.info("查询朋友圈文案列表");
        List<Moment> list = momentService.listAll();
        return Result.success(list);
    }

    @GetMapping("/{id}")
    @Operation(summary = "根据ID查询朋友圈文案")
    public Result<Moment> getById(@PathVariable Long id) {
        log.info("查询朋友圈文案, id={}", id);
        Moment moment = momentService.getById(id);
        return Result.success(moment);
    }

    @PostMapping
    @Operation(summary = "新增朋友圈文案")
    public Result add(@RequestBody MomentDTO momentDTO) {
        log.info("新增朋友圈文案：{}", momentDTO);
        Moment moment = new Moment();
        BeanUtils.copyProperties(momentDTO, moment);
        momentService.insert(moment);
        return Result.success();
    }

    @PutMapping
    @Operation(summary = "更新朋友圈文案")
    public Result update(@RequestBody Moment moment) {
        log.info("更新朋友圈文案：{}", moment);
        momentService.update(moment);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "删除朋友圈文案")
    public Result delete(@PathVariable Long id) {
        log.info("删除朋友圈文案, id={}", id);
        momentService.deleteById(id);
        return Result.success();
    }
}
