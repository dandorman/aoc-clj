(ns aoc.y2020.d11-alt
  (:require [clojure.set :as set]
            [clojure.string :as str]))

(defn ->seating [input]
  (mapv vec input))

(defn coords-for [seats f]
  (for [row (range (count seats))
        col (range (count (nth seats row)))
        :when (f seats row col)]
    [row col]))

(defn available-coords [seats]
  (coords-for seats (fn [coords row col]
                      (= \L (get-in seats [row col])))))

(defn adjacent [seats [row col :as coords]]
  (for [row-delta (range -1 2)
        col-delta (range -1 2)
        :let [row' (+ row row-delta)
              col' (+ col col-delta)
              coords' [row' col']]
        :when (and (not= coords coords')
                   (< -1 row' (count seats))
                   (< -1 col' (count (nth seats row')))
                   (not= \. (get-in seats coords')))]
    coords'))

(defn sightlines [seats [row col]]
  (for [row-delta (range -1 2)
        col-delta (range -1 2)
        :when (not= 0 row-delta col-delta)]
    (->> [row col]
         (iterate (fn [[r c]] [(+ r row-delta) (+ c col-delta)]))
         (drop 1)
         (drop-while (fn [[r c]]
                       (and (< -1 r (count seats))
                            (< -1 c (count (nth seats r)))
                            (= \. (get-in seats [r c])))))
         first)))

(defn count-occupied
  ([seats]
   (->> seats
        (filter #{\#})
        count))
  ([seats coords]
   (->> coords
        (map #(get-in seats %))
        count-occupied)))

(defn step-seat [seats lookup crowded coords]
  (let [seat (get-in seats coords)
        mebbe (lookup seats coords)
        occupied (->> mebbe (map (partial get-in seats)) (filter #{\#}))]
    (cond
      (and (= seat \L) (zero? (count occupied))) {:coords coords, :to \#, :affected (set mebbe)}
      (and (= seat \#) (<= crowded (count occupied))) {:coords coords, :to \L, :affected (set mebbe)}
      :else nil)))

(defn step [{:keys [seats coords] :as state}]
  (reduce (fn [{:keys [lookup crowded] :as result} [row col :as coords]]
            (if-let [{:keys [to affected]} (step-seat seats lookup crowded coords)]
              (-> result
                  (update :seats assoc-in coords to)
                  (update :coords conj coords)
                  (update :coords set/union affected))
              result))
          (assoc state :coords #{})
          coords))

(defn solve [input lookup-seats crowded]
  (let [seats (->seating (str/split-lines input))
        coords (into #{} (available-coords seats))]
    (->> {:seats seats :coords coords :lookup lookup-seats :crowded crowded}
         (iterate step)
         (drop-while #(not (empty? (:coords %))))
         first
         :seats
         flatten
         (filter #{\#})
         count)))

(defn part-1 [input]
  (solve input adjacent 4))

(defn part-2 [input]
  (solve input sightlines 5))
