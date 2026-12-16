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

    /**
     * Creates the account controller with its record service.
     *
     * @param recordService the service used for record operations
     */
    public PrivateAccountController(RecordService recordService) {
        this.recordService = recordService;
    }

    /**
     * Displays the current user's records and record counts, optionally filtered by status.
     *
     * @param model the model to populate with account and record data
     * @param filterMode the optional record status filter
     * @return the account page view name
     */
    @GetMapping
    public String getMainPage(Model model, @RequestParam(name = "filter", required = false) String filterMode) {
        RecordsContainerDto records = recordService.findAllRecords(filterMode);
        model.addAttribute("userName", records.getUserName());
        model.addAttribute("numberOfDoneRecords", records.getNumberOfDoneRecords());
        model.addAttribute("numberOfActiveRecords", records.getNumberOfActiveRecords());
        model.addAttribute("records", records.getRecords());
        return "private/account-page";
    }

    /**
     * Adds a record for the current user and redirects to the account page.
     *
     * @param title the title of the record to add
     * @return the redirect to the account page
     */
    @Operation(summary = "Add Record")
    @PostMapping("/add-record")
    public String addRecord(@RequestParam String title) {
        recordService.saveRecord(title);
        return REDIRECT_FULL_URL;
    }

    /**
     * Marks a record as done and redirects to the account page.
     *
     * @param id the ID of the record to update
     * @param filterMode the optional filter to preserve in the redirect URL
     * @return the account page redirect, including the filter when it is not blank
     */
    @PostMapping("/make-record-done")
    public String makeRecordDone(@RequestParam int id,
                                 @RequestParam(name = "filter", required = false) String filterMode) {
        recordService.updateRecordStatus(id, RecordStatus.DONE);
        return REDIRECT_FULL_URL + (!StringUtils.isBlank(filterMode) ? "?filter=" + filterMode : "");
    }

    /**
     * Deletes a record and redirects to the account page.
     *
     * @param id the ID of the record to delete
     * @param filterMode the optional filter to preserve in the redirect URL
     * @return the account page redirect, including the filter when it is not blank
     */
    @Operation(summary = "Delete Record")
    @PostMapping("/delete-record")
    public String deleteRecord(@RequestParam int id,
                               @RequestParam(name = "filter", required = false) String filterMode) {
        recordService.deleteRecord(id);
        return REDIRECT_FULL_URL + (!StringUtils.isBlank(filterMode) ? "?filter=" + filterMode : "");
    }
}