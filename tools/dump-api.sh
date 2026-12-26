#!/usr/bin/env bash
# Writes the signatures of the real Minecraft 1.21.11 (mapped with Mojang names) and Fabric API classes,
# so the port can be written against the actual API.
mkdir -p api-dump
WHERE=api-dump/where.txt
echo "java: $(java -version 2>&1 | head -1)" > $WHERE
echo "--- candidate jars" >> $WHERE
find ~/.gradle -type f -name '*.jar' -size +4M 2>/dev/null | grep -i -E 'minecraft|loom|fabric' >> $WHERE
N=0
for J in $(find ~/.gradle -type f -name '*.jar' -size +4M 2>/dev/null | grep -i -E 'minecraft|loom'); do
  if unzip -Z1 "$J" 2>/dev/null | grep -q '^net/minecraft/world/entity/Entity.class$'; then
    N=$((N+1))
    echo "mapped minecraft jar #$N: $J" >> $WHERE
    unzip -Z1 "$J" | grep '\.class$' | grep -v '\$[0-9]' | sed 's/\.class$//' | tr / . > api-dump/classes-$N.txt
    split -l 400 api-dump/classes-$N.txt api-dump/chunk-$N-
    for C in api-dump/chunk-$N-*; do
      javap -p -cp "$J" $(cat $C) >> api-dump/minecraft-$N.txt 2>/dev/null
      rm -f $C
    done
  fi
done
# bytecode of the classes the mod's mixins target (to check the injection points)
for J in $(find ~/.gradle -type f -name '*.jar' -size +4M 2>/dev/null | grep -i -E 'minecraft|loom'); do
  if unzip -Z1 "$J" 2>/dev/null | grep -q '^net/minecraft/world/entity/Entity.class$'; then
    javap -p -c -cp "$J" $(cat tools/mixin-targets.txt) > api-dump/bytecode.txt 2>/dev/null
    break
  fi
done
M=0
for J in $(find ~/.gradle -type f -name '*.jar' 2>/dev/null | grep -i -E 'fabric'); do
  if unzip -Z1 "$J" 2>/dev/null | grep -q '^net/fabricmc/fabric/api/'; then
    M=$((M+1))
    echo "fabric api jar #$M: $J" >> $WHERE
    unzip -Z1 "$J" | grep '^net/fabricmc/fabric/api/.*\.class$' | grep -v '\$[0-9]' | sed 's/\.class$//' | tr / . > api-dump/fclasses.txt
    javap -p -cp "$J" $(cat api-dump/fclasses.txt) >> api-dump/fabric-api.txt 2>/dev/null
  fi
done
ls -la api-dump >> $WHERE
xz -9 -f api-dump/minecraft-*.txt api-dump/fabric-api.txt api-dump/bytecode.txt 2>/dev/null
rm -f api-dump/classes-*.txt api-dump/fclasses.txt
ls -la api-dump
