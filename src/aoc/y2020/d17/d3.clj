(ns aoc.y2020.d17.d3)

(defn parse [input]
  (into #{}
        (for [row (range (count input))
              col (range (count (nth input row)))
              :when (= \# (get-in input [row col]))]
          [row col 0])))

(defn neighbors [x y z]
  (for [dx (range -1 2)
        dy (range -1 2)
        dz (range -1 2)
        :when (not= 0 dx dy dz)]
    [(+ x dx) (+ y dy) (+ z dz)]))

(defn step [active]
  (let [candidates (reduce (fn [pos->nbrs [x y z]]
                             (reduce (fn [pos->nbrs [x y z]]
                                       (update pos->nbrs [x y z] (fnil inc 0)))
                                     pos->nbrs
                                     (neighbors x y z)))
                           {}
                           active)]
    (reduce-kv (fn [new-active pos nbrs]
                 (if (contains? active pos)
                   (if (<= 2 nbrs 3)
                     (conj new-active pos)
                     new-active)
                   (if (= nbrs 3)
                     (conj new-active pos)
                     new-active)))
               #{}
               candidates)))
