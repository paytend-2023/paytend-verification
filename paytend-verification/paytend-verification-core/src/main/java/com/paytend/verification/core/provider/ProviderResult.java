package com.paytend.verification.core.provider;

import lombok.Builder;
import lombok.Getter;

import java.util.ArrayList;
import java.util.List;

@Getter
@Builder
public class ProviderResult<T> {

    private final T payload;

    private final boolean success;

    private final List<String> sources;
}
