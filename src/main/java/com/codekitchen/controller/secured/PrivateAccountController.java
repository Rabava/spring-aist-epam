package com.codekitchen.controller.secured;

import io.swagger.v3.oas.annotations.Operation;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import com.codekitchen.entity.RecordStatus;
import com.codekitchen.entity.dto.RecordsContainerDto;
import com.codekitchen.service.RecordService;

@Controller
@RequestMapping("/account")
public class PrivateAccountController {
    private final RecordService recordService;
    private final String REDIRECT_FULL_URL = "redirect:/account";

    public PrivateAccountController(RecordService recordService) {
        this.recordService = recordService;
    }

    @GetMapping
    public String getMainPage(Model model, @RequestParam(name = "filter", required = false) String filterMode) {
        RecordsContainerDto records = recordService.findAllRecords(filterMode);
        model.addAttribute("userName", records.getUserName());
        model.addAttribute("numberOfDoneRecords", records.getNumberOfDoneRecords());
        model.addAttribute("numberOfActiveRecords", records.getNumberOfActiveRecords());
        model.addAttribute("records", records.getRecords());
        return "private/account-page";
    }

    //@RequestMapping(value = "/add-record", method = RequestMethod.POST)
    @Operation(summary = "Add Record")
    @PostMapping("/add-record")
    public String addRecord(@RequestParam String title) {
        recordService.saveRecord(title);
        return REDIRECT_FULL_URL;
    }

    //@RequestMapping(value = "/make-record-done", method = RequestMethod.POST)
    @PostMapping("/make-record-done")
    public String makeRecordDone(@RequestParam int id,
                                 @RequestParam(name = "filter", required = false) String filterMode) {
        recordService.updateRecordStatus(id, RecordStatus.DONE);
        return REDIRECT_FULL_URL + (!StringUtils.isBlank(filterMode) ? "?filter=" + filterMode : "");
    }

    @Operation(summary = "Delete Record")
    @PostMapping("/delete-record")
    public String deleteRecord(@RequestParam int id,
                               @RequestParam(name = "filter", required = false) String filterMode) {
        recordService.deleteRecord(id);
        return REDIRECT_FULL_URL + (!StringUtils.isBlank(filterMode) ? "?filter=" + filterMode : "");
    }
}