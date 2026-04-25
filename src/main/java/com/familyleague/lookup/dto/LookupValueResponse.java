package com.familyleague.lookup.dto;

import com.familyleague.lookup.entity.LookupValue;

public class LookupValueResponse {

	private Long id;
	private String lookupKey;
	private String lookupValue;
	private String displayName;
	private String description;
	private Integer sortOrder;

	public static LookupValueResponse from(LookupValue lv) {
		LookupValueResponse r = new LookupValueResponse();
		r.id = lv.getId();
		r.lookupKey = lv.getLookupKey();
		r.lookupValue = lv.getLookupValue();
		r.displayName = lv.getDisplayName();
		r.description = lv.getDescription();
		r.sortOrder = lv.getSortOrder();
		return r;
	}

	public Long getId() { return id; }
	public String getLookupKey() { return lookupKey; }
	public String getLookupValue() { return lookupValue; }
	public String getDisplayName() { return displayName; }
	public String getDescription() { return description; }
	public Integer getSortOrder() { return sortOrder; }
}
