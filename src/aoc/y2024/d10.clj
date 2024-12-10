(ns aoc.y2024.d10
  (:require
    [aoc.util :as u]))

(defn parse-input [input]
  (->> input
       u/str->grid
       (u/map-grid (fn [% _]
                     (try
                       (u/char->long %)
                       (catch AssertionError _
                         nil))))))

(defn valid-neighbors [grid target [r c]]
  (filterv #(= target (get-in grid %))
    [[(dec r) c]
     [r (inc c)]
     [(inc r) c]
     [r (dec c)]]))

(defn hike [grid trails]
  (let [target (inc (get-in grid (first trails)))]
    (into (if (vector? trails) [] #{})
          (mapcat (partial valid-neighbors grid target))
          trails)))

(defn full-trails [grid trails]
  (->> trails
       (iterate (partial hike grid))
       (drop-while #(not= 9 (get-in grid (first %))))
       first))

(defn trailheads [grid]
  (for [r (range (u/grid-height grid))
        c (range (u/grid-width grid))
        :let [trailhead [r c]]
        :when (= 0 (get-in grid trailhead))]
    trailhead))

(defn solve [make-coll input]
  (let [grid (parse-input input)
        trailheads (trailheads grid)]
    (transduce
      (map #(count (full-trails grid (make-coll %))))
      +
      trailheads)))

(def part-1 (partial solve hash-set))

(def part-2 (partial solve vector))
