(ns aoc.y2021.d17)

(defn step [{[x y] :pos [vx vy] :vel}]
  (let [pos [(+ x vx) (+ y vy)]
        vx (cond-> vx (pos? vx) dec (neg? vx) inc)]
    {:pos pos :vel [vx (dec vy)]}))

(defn part-1 []
  (let [[x-min x-max] [206 250]
        [y-min y-max] [-105 -57]]
    (apply max
      (for [x-vel (range 20 300)
            y-vel (range -200 300)
            :let [vel [x-vel y-vel]
                  local-max (atom 0)]
            :when (->> {:pos [0 0] :vel vel}
                       (iterate step)
                       (take-while (fn [{[_ y] :pos}] (<= y-min y)))
                       (map (fn [{[_ y] :pos :as state}]
                              (if (< @local-max y) (swap! local-max (constantly y)))
                              state))
                       (some (fn [{[x y] :pos}] (and (<= x-min x x-max) (<= y-min y y-max)))))]
        @local-max))))

(def part-2 []
  (let [[x-min x-max] [206 250]
        [y-min y-max] [-105 -57]]
    (count
      (for [x-vel (range 20 300)
            y-vel (range -200 300)
            :let [vel [x-vel y-vel]]
            :when (->> {:pos [0 0] :vel vel}
                       (iterate step)
                       (take-while (fn [{[_ y] :pos}] (<= y-min y)))
                       (some (fn [{[x y] :pos}] (and (<= x-min x x-max) (<= y-min y y-max)))))]
        vel))))