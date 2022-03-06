(ns aoc.y2020.d12
  (:require [aoc.y2020.d12.part-1 :as part-1]
            [aoc.y2020.d12.part-2 :as part-2]))

(defn step [process-command {:keys [commands] :as state}]
  (let [[command & commands] commands
        [_ cmd amt] (re-matches #"^([NSEWLRF])(\d+)$" command)
        amt (Long/parseLong amt)]
    (process-command cmd amt (assoc state :commands commands))))

(defn solve [process-command state]
  (->> state
       (iterate (partial step process-command))
       (drop-while #(seq (:commands %)))
       first
       :pos
       (map #(Math/abs %))
       (reduce +)))

(defn part-1 [input]
  (solve part-1/process-command {:pos [0 0] :facing "E" :commands input}))

(defn part-2 [input]
  (solve part-2/process-command {:pos [0 0] :waypoint [10 1] :commands input}))
