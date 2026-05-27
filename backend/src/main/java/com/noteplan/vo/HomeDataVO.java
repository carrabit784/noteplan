package com.noteplan.vo;

import com.noteplan.entity.Note;
import com.noteplan.entity.Schedule;
import com.noteplan.entity.Tag;
import lombok.Data;

import java.util.List;

@Data
public class HomeDataVO {
    private List<Note> notes;
    private List<Schedule> schedules;
    private List<Tag> tags;
}
