#!/bin/sh
# The food chain check: compiles the mod's real size rules (entity/ecology/FoodChainRules.java, no Minecraft classes)
# with FoodChainCheck, which reads the entity type tags (data/prehistoricreborn/tags/entity_type) and checks them
# against the full list of Minecraft 1.21.1 living entity types and their hitboxes: every vanilla mob classified, every
# tag id real, no contradictions; then the predator / prey / foe size tables and the fliers' carry rule (nothing as big as
# the flier itself: the Dimorphodon carries no chicken, rabbit, cat, fox or player). Prints the tables; exits 1 on a failure.
cd "$(dirname "$0")"
M=../../src/main/java/com/prehistoricreborn
rm -rf out && javac -d out FoodChainCheck.java $M/entity/ecology/FoodChainRules.java && java -cp out FoodChainCheck ../../src/main/resources/data/prehistoricreborn/tags/entity_type
