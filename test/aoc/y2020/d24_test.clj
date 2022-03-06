(ns aoc.y2020.d24-test
  (:require [aoc.y2020.d24 :refer [part-1 part-2]]
            [aoc.y2020.test-utils :refer [day-lines]]
            [clojure.test :refer :all]))

(def example ["sesenwnenenewseeswwswswwnenewsewsw"
              "neeenesenwnwwswnenewnwwsewnenwseswesw"
              "seswneswswsenwwnwse"
              "nwnwneseeswswnenewneswwnewseswneseene"
              "swweswneswnenwsewnwneneseenw"
              "eesenwseswswnenwswnwnwsewwnwsene"
              "sewnenenenesenwsewnenwwwse"
              "wenwwweseeeweswwwnwwe"
              "wsweesenenewnwwnwsenewsenwwsesesenwne"
              "neeswseenwwswnwswswnw"
              "nenwswwsewswnenenewsenwsenwnesesenew"
              "enewnwewneswsewnwswenweswnenwsenwsw"
              "sweneswneswneneenwnewenewwneswswnese"
              "swwesenesewenwneswnwwneseswwne"
              "enesenwswwswneneswsenwnewswseenwsese"
              "wnwnesenesenenwwnenwsewesewsesesew"
              "nenewswnwewswnenesenwnesewesw"
              "eneswnwswnwsenenwnwnwwseeswneewsenese"
              "neswnwewnwnwseenwseesewsenwsweewe"
              "wseweeenwnesenwwwswnew"])

(deftest part-1-test
  (testing "example"
    (is (= 10 (part-1 example))))
  (testing "input"
    (is (= 317 (part-1 (day-lines 24))))))

(deftest part-2-test
  (testing "example"
    (are [days tiles] (= tiles (part-2 example days))
                      1 15
                      2 12
                      3 25
                      4 14
                      5 23
                      6 28
                      7 41
                      8 37
                      9 49
                      10 37

                      20 132
                      30 259
                      40 406
                      50 566
                      60 788
                      70 1106
                      80 1373
                      90 1844
                      100 2208))
  (testing "input"
    (is (= 3804 (part-2 (day-lines 24) 100)))))
