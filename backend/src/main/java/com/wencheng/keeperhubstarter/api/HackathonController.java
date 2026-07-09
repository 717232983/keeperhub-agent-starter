package com.wencheng.keeperhubstarter.api;

import com.wencheng.keeperhubstarter.model.HackathonProfile;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/hackathon")
public class HackathonController {

    @GetMapping
    public HackathonProfile get() {
        return HackathonProfile.keeperHub();
    }
}
