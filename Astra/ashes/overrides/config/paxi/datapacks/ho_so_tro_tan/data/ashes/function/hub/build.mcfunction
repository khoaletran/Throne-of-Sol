execute store success score #solar_q0 hs_wait run place template ashes:solar/hub_q0 -1571 99 -35
execute store success score #solar_q1 hs_wait run place template ashes:solar/hub_q1 -1536 99 -35
execute store success score #solar_q2 hs_wait run place template ashes:solar/hub_q2 -1571 99 0
execute store success score #solar_q3 hs_wait run place template ashes:solar/hub_q3 -1536 99 0
execute if score #solar_q0 hs_wait matches 1 if score #solar_q1 hs_wait matches 1 if score #solar_q2 hs_wait matches 1 if score #solar_q3 hs_wait matches 1 run function ashes:hub/finish
