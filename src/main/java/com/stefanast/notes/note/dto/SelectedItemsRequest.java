package com.stefanast.notes.note.dto;

import jakarta.validation.constraints.NotNull;

import java.util.List;

public record SelectedItemsRequest(@NotNull List<String> selectedItems) {}
