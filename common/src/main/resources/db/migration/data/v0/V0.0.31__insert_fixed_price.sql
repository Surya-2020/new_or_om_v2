update order_management.brand
set fixed_price = case
    when name in ('Sixt', 'MBAM') then true
    else false
end