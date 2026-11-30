package com.elasticcommerceengine.queryrule.domain;

public sealed interface RuleAction permits BoostProduct, PinProduct, HideProduct {
}
