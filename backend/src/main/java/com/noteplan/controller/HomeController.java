package com.noteplan.controller;

import com.noteplan.entity.Note;
import com.noteplan.entity.Schedule;
import com.noteplan.entity.Tag;
import com.noteplan.service.NoteService;
import com.noteplan.service.ScheduleService;
import com.noteplan.service.TagService;
import com.noteplan.vo.HomeDataVO;
import com.noteplan.vo.Result;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/home")
@RequiredArgsConstructor
@CrossOrigin(origins = "http://localhost:5174")
public class HomeController {

    private final NoteService noteService;
    private final ScheduleService scheduleService;
    private final TagService tagService;

    @GetMapping
    public Result<HomeDataVO> getHomeData() {
        HomeDataVO vo = new HomeDataVO();
        vo.setNotes(noteService.getAllNotes());
        vo.setSchedules(scheduleService.getAllSchedules());
        vo.setTags(tagService.getAllTags());
        return Result.success(vo);
    }

    @GetMapping("/search")
    public Result<HomeDataVO> search(@RequestParam String keyword) {
        HomeDataVO vo = new HomeDataVO();
        vo.setNotes(noteService.searchNotes(keyword));
        vo.setSchedules(scheduleService.searchSchedules(keyword));
        vo.setTags(tagService.getAllTags());
        return Result.success(vo);
    }
}
